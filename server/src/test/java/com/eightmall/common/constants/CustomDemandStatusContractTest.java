package com.eightmall.common.constants;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.Test;

class CustomDemandStatusContractTest {

    private static final Path CONTRACT_PATH = Path.of("..", "docs", "contracts", "custom-demand-status.contract.json");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Test
    void shouldMatchStatusOrderContract() throws IOException {
        JsonNode contract = readContract();
        assertEquals(readTextList(contract.get("statusOrder")), CustomDemandStatus.ALL);
    }

    @Test
    void shouldMatchTransitionContract() throws IOException {
        JsonNode contract = readContract().get("transitions");
        for (String status : CustomDemandStatus.ALL) {
            assertEquals(readTextList(contract.get(status)), CustomDemandStatus.TRANSITIONS.get(status));
        }
    }

    private JsonNode readContract() throws IOException {
        return OBJECT_MAPPER.readTree(Files.readString(CONTRACT_PATH));
    }

    private List<String> readTextList(JsonNode node) {
        List<String> result = new ArrayList<>();
        Iterator<JsonNode> iterator = node.elements();
        while (iterator.hasNext()) {
            result.add(iterator.next().asText());
        }
        return result;
    }
}
