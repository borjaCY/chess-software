package software.ulpgc.chess.architecture;

public interface Operation {
    Output execute(Input input);

    interface Input {
        String get(String key);
    }

    interface Output {
        int status();
        byte[] result();
        static Output of(int status, String result) {
            return new Output() {
                @Override
                public int status() {
                    return status;
                }

                @Override
                public byte[] result() {
                    return result.getBytes();
                }
            };
        }
        static Output error(int status, String code, String message) {
            return of(status, "{\"error\":\"" + code + "\",\"message\":\"" + message + "\"}");
        }
    }
}
