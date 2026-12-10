package dev.kolyahvh.client.module;

public abstract class ClientSetting {
    private final String name;

    protected ClientSetting(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public static final class BooleanValue extends ClientSetting {
        private boolean value;

        public BooleanValue(String name, boolean value) {
            super(name);
            this.value = value;
        }

        public boolean getValue() {
            return value;
        }

        public void setValue(boolean value) {
            this.value = value;
        }

        public void toggle() {
            value = !value;
        }
    }

    public static final class NumberValue extends ClientSetting {
        private final double min;
        private final double max;
        private final double step;
        private double value;

        public NumberValue(String name, double min, double max, double step, double value) {
            super(name);
            this.min = min;
            this.max = max;
            this.step = step;
            setValue(value);
        }

        public double getMin() {
            return min;
        }

        public double getMax() {
            return max;
        }

        public double getValue() {
            return value;
        }

        public void setValue(double value) {
            double bounded = Math.max(min, Math.min(max, value));
            if (step > 0.0D) {
                bounded = min + Math.round((bounded - min) / step) * step;
            }
            this.value = Math.max(min, Math.min(max, bounded));
        }
    }

    public static final class ModeValue extends ClientSetting {
        private final String[] modes;
        private int index;

        public ModeValue(String name, String... modes) {
            super(name);
            if (modes == null || modes.length == 0) {
                throw new IllegalArgumentException("A mode setting needs at least one value.");
            }
            this.modes = modes.clone();
            this.index = 0;
        }

        public String[] getModes() {
            return modes.clone();
        }

        public int getIndex() {
            return index;
        }

        public void setIndex(int index) {
            this.index = Math.max(0, Math.min(modes.length - 1, index));
        }

        public String getValue() {
            return modes[index];
        }

        public void cycle() {
            index = (index + 1) % modes.length;
        }
    }
}
