package fr.iglee42.createcasing.block;

import com.zurrtum.create.content.kinetics.RotationPropagator;
import com.zurrtum.create.content.kinetics.transmission.SplitShaftBlockEntity;
import fr.iglee42.createcasing.CCTransmissions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.ticks.TickPriority;

public class AutoClutchBlockEntity extends SplitShaftBlockEntity {
    public enum Mode {
        USED_STRESS, REMAINING_STRESS, MAX_STRESS, SPEED
    }

    public enum Operation {
        LESS("<"), EQUALS("="), GREATER(">");

        public final String symbol;

        Operation(String symbol) {
            this.symbol = symbol;
        }

        private boolean test(int value, int configured) {
            return switch (this) {
                case LESS -> value < configured;
                case EQUALS -> value == configured;
                case GREATER -> value > configured;
            };
        }
    }

    private int configuredValue = 1024;
    private Mode mode = Mode.USED_STRESS;
    private Operation operation = Operation.GREATER;
    private boolean active;
    private int previousOutput;

    public AutoClutchBlockEntity(BlockPos pos, BlockState state) {
        super(CCTransmissions.AUTO_CLUTCH, pos, state);
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        return hasSource() && face != getSourceFacing() && active ? 0 : 1;
    }

    /** The number the condition is about. */
    private int value() {
        return switch (mode) {
            case USED_STRESS -> (int) stress;
            case REMAINING_STRESS -> (int) (capacity - stress);
            case MAX_STRESS -> (int) capacity;
            case SPEED -> (int) Math.abs(speed);
        };
    }

    public int getComparatorOutput() {
        return active ? 15 : (int) Mth.clamp((float) value() / configuredValue * 15, 0, 15);
    }

    @Override
    public void tick() {
        super.tick();
        // While detached and waiting to reconnect it reads no speed or stress, which must not count.
        if (level == null || level.isClientSide()
            || level.getBlockTicks().hasScheduledTick(worldPosition, getBlockState().getBlock())) {
            return;
        }
        int output = getComparatorOutput();
        if (output != previousOutput) {
            previousOutput = output;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        boolean now = operation.test(value(), configuredValue);
        if (now != active || getBlockState().getValue(AutoClutchBlock.ACTIVE) != now) {
            active = now;
            RotationPropagator.handleRemoved(level, worldPosition, this);
            level.scheduleTick(worldPosition, getBlockState().getBlock(), 1, TickPriority.EXTREMELY_HIGH);
            level.setBlock(worldPosition, getBlockState().setValue(AutoClutchBlock.ACTIVE, now), 2);
            setChanged();
        }
    }

    public int getConfiguredValue() {
        return configuredValue;
    }

    public Mode getMode() {
        return mode;
    }

    public Operation getOperation() {
        return operation;
    }

    public void configure(int value, Mode mode, Operation operation) {
        this.configuredValue = Math.max(0, value);
        this.mode = mode;
        this.operation = operation;
        setChanged();
        sendData();
    }

    @Override
    public void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putInt("ConfiguredValue", configuredValue);
        view.putInt("Mode", mode.ordinal());
        view.putInt("Operation", operation.ordinal());
        view.putBoolean("Active", active);
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        configuredValue = view.getIntOr("ConfiguredValue", 1024);
        mode = Mode.values()[Mth.clamp(view.getIntOr("Mode", 0), 0, Mode.values().length - 1)];
        operation = Operation.values()[Mth.clamp(view.getIntOr("Operation", 2), 0, Operation.values().length - 1)];
        active = view.getBooleanOr("Active", false);
    }
}
