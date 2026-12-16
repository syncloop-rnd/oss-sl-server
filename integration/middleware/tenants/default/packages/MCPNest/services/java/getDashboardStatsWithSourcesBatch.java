package packages.MCPNest.services.java;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mcpnest.core.tools.api.MCPGateway;
import com.eka.middleware.service.DataPipeline;
import com.eka.middleware.template.SnippetException;

public final class getDashboardStatsWithSourcesBatch {
    public static void main(DataPipeline dataPipeline) throws SnippetException {
try {
    List requests = dataPipeline.getAsList("requests");
    if (requests == null) {
        throw new IllegalArgumentException("requests must be an array");
    }

    List<Map<String, Object>> results = new ArrayList<>(requests.size());
    boolean hasFailures = false;
    for (Object item : requests) {
        try {
            results.add(MCPGateway.getDashboardStatsWithSources(asRequest(item)));
        } catch (Exception e) {
            hasFailures = true;
            results.add(failureResult(e));
        }
    }

    dataPipeline.put("result", results);
    dataPipeline.put("status", hasFailures ? "partial" : "success");
} catch (Exception e) {
    dataPipeline.clear();
    dataPipeline.put("status", "failed");
    dataPipeline.put("error", e.getMessage());
    throw new SnippetException(dataPipeline, "Dashboard stats batch failed", e);
}
    }

private static Map<String, Object> asRequest(Object item) {
    if (!(item instanceof Map<?, ?> request)) {
        throw new IllegalArgumentException("Each requests item must be an object");
    }
    Map<String, Object> result = new LinkedHashMap<>();
    request.forEach((key, value) -> result.put(String.valueOf(key), value));
    return result;
}

private static Map<String, Object> failureResult(Exception error) {
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("success", false);
    String message = error.getMessage();
    result.put("message", message == null || message.isBlank() ? "Stats request failed" : message);
    return result;
}
}
