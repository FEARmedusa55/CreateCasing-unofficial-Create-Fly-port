package fr.iglee42.createcasing.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ExtraCodecs;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.io.InputStreamReader;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * An atlas sprite source that builds many textures at load time from Create Fly's textures, so none of Create's art is
 * shipped in this mod. The {@code manifest} (a JSON file) lists entries: a Create Fly {@code base} texture, a colour
 * {@code map} (pairs of ARGB hex, base colour to our colour) and an optional {@code overlay} texture holding the few
 * pixels that still differ. Each entry is added to the atlas as {@code id}.
 */
public record RecolourSpriteSource(Identifier manifest) implements SpriteSource
{
	private static final Logger LOGGER = LogUtils.getLogger();

	public static final MapCodec<RecolourSpriteSource> CODEC = RecordCodecBuilder.mapCodec(
		instance -> instance.group(
			Identifier.CODEC.fieldOf("manifest").forGetter(RecolourSpriteSource::manifest)
		).apply(instance, RecolourSpriteSource::new)
	);

	/** Makes {@code type} usable in atlas files. Vanilla keeps its source types in a private static map. */
	@SuppressWarnings("unchecked")
	public static void register(Identifier type)
	{
		try
		{
			Field field = SpriteSources.class.getDeclaredField("ID_MAPPER");
			field.setAccessible(true);
			((ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends SpriteSource>>) field.get(null)).put(type, CODEC);
		}
		catch (ReflectiveOperationException | RuntimeException e)
		{
			LOGGER.error("Could not register the recolour atlas source {}; many textures will be missing", type, e);
		}
	}

	@Override
	public void run(ResourceManager resources, Output output)
	{
		Optional<Resource> file = resources.getResource(this.manifest);
		if (file.isEmpty())
		{
			LOGGER.warn("Recolour manifest {} not found", this.manifest);
			return;
		}

		JsonArray entries;
		try (Reader reader = new InputStreamReader(file.get().open(), StandardCharsets.UTF_8))
		{
			entries = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("entries");
		}
		catch (IOException | RuntimeException e)
		{
			LOGGER.error("Could not read recolour manifest {}", this.manifest, e);
			return;
		}

		int skipped = 0;
		for (JsonElement element : entries)
		{
			JsonObject entry = element.getAsJsonObject();
			Identifier id = Identifier.parse(entry.get("id").getAsString());
			Optional<Resource> base = resources.getResource(TEXTURE_ID_CONVERTER.idToFile(Identifier.parse(entry.get("base").getAsString())));
			Optional<Resource> overlay = entry.has("overlay")
				? resources.getResource(TEXTURE_ID_CONVERTER.idToFile(Identifier.parse(entry.get("overlay").getAsString())))
				: Optional.empty();

			if (base.isEmpty() || (entry.has("overlay") && overlay.isEmpty()))
			{
				skipped++;
				LOGGER.debug("Skipping {}: base {} or overlay missing", id, entry.get("base").getAsString());
				continue;
			}

			Map<Integer, Integer> colours = new HashMap<>();
			for (JsonElement pair : entry.getAsJsonArray("map"))
			{
				JsonArray p = pair.getAsJsonArray();
				colours.put(Integer.parseUnsignedInt(p.get(0).getAsString(), 16), Integer.parseUnsignedInt(p.get(1).getAsString(), 16));
			}

			BitSet clear = new BitSet();
			if (entry.has("clear"))
				for (JsonElement index : entry.getAsJsonArray("clear"))
					clear.set(index.getAsInt());

			Resource baseRes = base.get();
			Resource overlayRes = overlay.orElse(null);
			int[] crop = null;
			if (entry.has("crop"))
			{
				JsonArray c = entry.getAsJsonArray("crop");
				crop = new int[]{c.get(0).getAsInt(), c.get(1).getAsInt(), c.get(2).getAsInt(), c.get(3).getAsInt()};
			}
			int[] window = crop;
			Optional<AnimationMetadataSection> animation = entry.has("animation")
				? AnimationMetadataSection.CODEC.parse(JsonOps.INSTANCE, entry.get("animation")).result()
				: Optional.empty();
			output.add(id, (DiscardableLoader) loader -> compose(id, baseRes, overlayRes, colours, clear, window, animation));
		}

		if (skipped > 0)
			LOGGER.warn("{}: skipped {} textures because Create Fly's base texture was not found", this.manifest, skipped);
	}

	private static SpriteContents compose(Identifier id, Resource baseRes, Resource overlayRes, Map<Integer, Integer> colours, BitSet clear, int[] window, Optional<AnimationMetadataSection> animation)
	{
		try (NativeImage base = read(baseRes); NativeImage overlay = overlayRes == null ? null : read(overlayRes))
		{
			int width = window != null ? window[2] : base.getWidth();
			int height = window != null ? window[3] : base.getHeight();
			int offsetX = window != null ? window[0] : 0;
			int offsetY = window != null ? window[1] : 0;
			boolean useOverlay = overlay != null && overlay.getWidth() == width && overlay.getHeight() == height;
			if (overlay != null && !useOverlay)
				LOGGER.warn("{}: overlay size does not match the base; ignoring it", id);

			NativeImage result = new NativeImage(width, height, false);
			for (int y = 0; y < height; y++)
			{
				for (int x = 0; x < width; x++)
				{
					int pixel = base.getPixel(x + offsetX, y + offsetY);
					if ((pixel >>> 24) != 0)
						pixel = colours.getOrDefault(pixel, pixel);
					if (useOverlay)
					{
						int over = overlay.getPixel(x, y);
						if ((over >>> 24) != 0)
							pixel = over;
					}
					result.setPixel(x, y, clear.get(y * width + x) ? 0 : pixel);
				}
			}
			if (animation.isPresent())
				return new SpriteContents(id, animation.get().calculateFrameSize(width, height), result, animation, List.of(), Optional.empty());
			return new SpriteContents(id, new FrameSize(width, height), result);
		}
		catch (IOException e)
		{
			LOGGER.error("Could not build {}", id, e);
			NativeImage missing = new NativeImage(16, 16, false);
			for (int y = 0; y < 16; y++)
				for (int x = 0; x < 16; x++)
					missing.setPixel(x, y, ((x / 8 + y / 8) & 1) == 0 ? 0xFFFF00FF : 0xFF000000);
			return new SpriteContents(id, new FrameSize(16, 16), missing);
		}
	}

	private static NativeImage read(Resource resource) throws IOException
	{
		try (InputStream in = resource.open())
		{
			return NativeImage.read(in);
		}
	}

	@Override
	public MapCodec<? extends SpriteSource> codec()
	{
		return CODEC;
	}
}
