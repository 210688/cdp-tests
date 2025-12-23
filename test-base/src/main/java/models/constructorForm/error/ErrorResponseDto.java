package models.constructorForm.error;

import lombok.Data;
import lombok.Getter;

@Getter
public class ErrorResponseDto {
    private InnerException innerException;

    @Getter
    public static class InnerException {
        private String message;
        private Data data;
        private InnerException innerException;

        @Getter
        public static class Data {
            private String sqlState;
            private String messageText;
            private String type;
        }
    }
}
