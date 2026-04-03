package data.enums.constructorForm2;

import static helpers.EnvironmentHelper.isPreprodCdpV2;

public enum FormsEnvironmentConfig {

        FORM_DATA_PREPROD_CDP_2_0(
                "d6e83a94-0730-47b5-bf76-926d4e8b9e18",
                "FORM_ACTIONS",
                303,
                "Возможности"
        ),
        FORM_DATA_PROD_CDP_2_0(
                "d6e83a94-0730-47b5-bf76-926d4e8b9e18",
                "FORM_ACTIONS",
                302,
                "Возможности"
        );

        public final String guid;
        public final String code;
        public final int id;
        public final String name;

    FormsEnvironmentConfig(
                String guid,
                String code,
                int id,
                String name
        ) {
            this.guid = guid;
            this.code = code;
            this.id = id;
            this.name = name;
        }

        /**
         * Получить конфигурацию для текущей среды (прод или препрод).
         */
        public static FormsEnvironmentConfig getEnvironmentForm() {
            return isPreprodCdpV2()
                    ? FORM_DATA_PREPROD_CDP_2_0
                    : FORM_DATA_PROD_CDP_2_0;
        }
    }

