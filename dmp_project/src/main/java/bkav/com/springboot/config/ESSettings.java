package bkav.com.springboot.config;

public class ESSettings {
    public interface Indexes {
        String TOKHAIYTE = "tkyt";
        String MOVEHISTORY = "movehistory";
        String TOKHAI = "tokhaiyte";
    }

    public enum MaxResulTKYTWindow {
        TOKHAIYTE(70000000);

        private int value;

        private MaxResulTKYTWindow(int value) {
            this.value = value;
        }

        public int value() {
            return value;
        }
    }

    public enum MaxResulMoveHistoryWindow {
        MOVEHISTORY(50000000);

        private int value;

        private MaxResulMoveHistoryWindow(int value) {
            this.value = value;
        }

        public int value() {
            return value;
        }
    }

    public enum MaxResulToKhaiWindow {
        TOKHAI(70000000);

        private int value;

        private MaxResulToKhaiWindow(int value) {
            this.value = value;
        }

        public int value() {
            return value;
        }
    }
}
