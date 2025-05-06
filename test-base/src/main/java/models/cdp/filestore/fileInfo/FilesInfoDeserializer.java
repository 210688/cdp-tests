package models.cdp.filestore.fileInfo;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FilesInfoDeserializer extends JsonDeserializer<FilesInfoWrapperResponse> {

    private final ObjectMapper mapper = new ObjectMapper();


    @Override
    public FilesInfoWrapperResponse deserialize(JsonParser jsonParser, DeserializationContext ctxt) throws IOException {

        JsonNode node = jsonParser.getCodec().readTree(jsonParser);
        List<FilesInfoListResponse> files = new ArrayList<>();

           //Является ли объект массивом или одиночным объектом
        if (node.isArray()) {
            for (JsonNode jsonNode : node) {
                FilesInfoListResponse file = mapper.treeToValue(jsonNode, FilesInfoListResponse.class);
                files.add(file);
            }
        } else {
            FilesInfoListResponse file = mapper.treeToValue(node, FilesInfoListResponse.class);
            files.add(file);
        }

        return new FilesInfoWrapperResponse(files);
    }
}