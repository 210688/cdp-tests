package models.constructorForm.update;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Attribute{

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("discriminator")
    private String discriminator;
}
