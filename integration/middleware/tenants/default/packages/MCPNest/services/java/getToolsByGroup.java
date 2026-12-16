package packages.MCPNest.services.java;
import mcpnest.core.tools.api.MCPGateway;
import com.eka.middleware.service.DataPipeline;
import com.eka.middleware.template.SnippetException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
public final class getToolsByGroup{
	public static final void main(DataPipeline dataPipeline) throws SnippetException{
try {
            String groupId = stringValue(dataPipeline.getString("groupID")).toLowerCase(Locale.ROOT);
            Integer requestedOffset = dataPipeline.getInteger("offset");
            int offset = requestedOffset == null ? 0 : Math.max(0, requestedOffset);
            Integer requestedLimit = dataPipeline.getInteger("limit");
            int limit = requestedLimit == null || requestedLimit <= 0
                    ? PAGE_SIZE : Math.min(requestedLimit, PAGE_SIZE);

            Map<String, Object> result = new LinkedHashMap<>();
            List<Map<String, Object>> mcps = new ArrayList<>();
            List<Map<String, Object>> collections = new ArrayList<>();
  
   			Object keywords = dataPipeline.get("keywords");
  			Object zoomLevel = dataPipeline.get("zoomLevel");
            Object startDate = dataPipeline.get("startDate");
            Object endDate = dataPipeline.get("endDate");

            
			long mcpCount = 0l;
            long collectionCount =0l;
            if ("mcp".equals(groupId) || "all".equals(groupId)) {
               Map<String, Object> request = new LinkedHashMap<>();
                request.put("keywords", keywords);
                request.put("offset", offset);
                request.put("limit", limit);
              	if (zoomLevel != null) request.put("zoomLevel", zoomLevel);
                if (startDate != null) request.put("startDate", startDate);
                if (endDate != null) request.put("endDate", endDate);
               
                List<Map<String, Object>> parents = MCPGateway.listMcpsInDateRangeFromDb(request);
              	mcpCount = MCPGateway.countMcpsInDateRangeFromDb(request);
                for (Map<String, Object> parent : parents) {
                    mcps.add(mcpGroup(parent));
                }
            }
            if ("agent".equals(groupId) || "all".equals(groupId)) {
                Map<String, Object> request = new LinkedHashMap<>();
              	request.put("keywords", keywords);
                request.put("offset", offset);
                request.put("limit", limit);
              	if (zoomLevel != null) request.put("zoomLevel", zoomLevel);
                if (startDate != null) request.put("startDate", startDate);
                if (endDate != null) request.put("endDate", endDate);
                List<Map<String, Object>> parents = MCPGateway.listCollectionsInDateRangeFromDb(request);
                collectionCount = MCPGateway.countCollectionsInDateRangeFromDb(request);

                for (Map<String, Object> parent : parents) {
                    collections.add(collectionGroup(parent));
                }
            }
            if (!"mcp".equals(groupId) && !"agent".equals(groupId) && !"all".equals(groupId)) {
                throw new IllegalArgumentException("groupID must be 'mcp', 'agent', or 'all'");
            }
            result.put("mcps", mcps);
            result.put("collections", collections);

            result.put("mcpCount", mcpCount);
            result.put("collectionCount", collectionCount);
            result.put("totalCount", mcpCount + collectionCount);

            dataPipeline.put("result", result);
            dataPipeline.put("status", "success");
        } catch (Exception e) {
            dataPipeline.clear();
            dataPipeline.put("status", "failed");
            dataPipeline.put("error", e.getMessage() == null ? "getToolsByGroup failed" : e.getMessage());
            throw new SnippetException(dataPipeline, "getToolsByGroup failed", e);
        }
	}
private static final int PAGE_SIZE = 200;


 private static String[] asStringArray(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String[] array) {
            return array;
        }
        if (value instanceof List<?> list) {
            String[] result = new String[list.size()];
            for (int i = 0; i < list.size(); i++) {
                result[i] = String.valueOf(list.get(i));
            }
            return result;
        }
        return new String[] { String.valueOf(value) };
    }

    private static Map<String, Object> mcpGroup(Map<String, Object> parent) {
        String mcpId = stringValue(parent.get("mcpId"));
        Map<String, Object> stats = MCPGateway.getDashboardStats(Map.of("mcpId", mcpId));
        Map<String, Map<String, Object>> toolStats = statsById(stats, "tools", "toolId");

        Map<String, Object> group = new LinkedHashMap<>();
        group.put("groupId", mcpId);
        group.put("mcpId", mcpId);
        group.put("mcpAlias", parent.get("alias"));
        group.put("mcpName", parent.get("name"));
        group.put("alias", parent.get("alias"));
        group.put("name", parent.get("name"));
        group.put("endpoint", parent.get("endpoint"));
        group.put("endpointType", parent.get("endpointType"));
        group.put("authType", parent.get("authType"));
        group.put("packageName", parent.get("packageName"));
        group.put("categories", parent.get("categories"));
        group.put("authInfo", parent.get("authInfo"));
        group.put("description", parent.get("description"));
        group.put("internal", parent.get("internal"));
        group.put("enabled", parent.get("enabled"));
        group.put("ready", parent.get("ready"));
        group.put("active", parent.get("active"));
        group.put("userId", parent.get("userId"));
        group.put("userIds", parent.get("userIds"));
        addUsage(group, stats);
        group.put("tools", listMcpTools(mcpId, toolStats));
        return group;
    }

    private static Map<String, Object> collectionGroup(Map<String, Object> parent) {
        String collectionId = stringValue(parent.get("collectionId"));
        Map<String, Object> stats = MCPGateway.getDashboardStats(Map.of("collectionId", collectionId));
        Map<String, Map<String, Object>> toolStats = statsById(stats, "tools", "collectionToolId");

        Map<String, Object> group = new LinkedHashMap<>();
        group.put("groupId", collectionId);
        group.put("collectionId", collectionId);
        group.put("collectionName", parent.get("collectionName"));
        group.put("description", parent.get("description"));
        group.put("enabled", parent.get("enabled"));
        addUsage(group, stats);
        group.put("tools", listCollectionTools(collectionId, toolStats));
        return group;
    }

    private static List<Map<String, Object>> listMcpTools(String mcpId,
            Map<String, Map<String, Object>> toolStats) {
        List<Map<String, Object>> result = new ArrayList<>();
        int offset = 0;
        while (true) {
            List<Map<String, Object>> page = MCPGateway.listToolsByMcpId(mcpId, null, offset, PAGE_SIZE);
            if (page == null || page.isEmpty()) {
                break;
            }
            for (Map<String, Object> tool : page) {
                String toolId = stringValue(tool.get("toolId"));
                String name = stringValue(tool.get("name"));
                Map<String, Object> child = new LinkedHashMap<>();
                child.put("toolId", tool.get("toolId"));
                child.put("mcpId", tool.get("mcpId"));
                child.put("toolName", name);
                child.put("alias", name);
                child.put("description", tool.get("description"));
                child.put("enabled", tool.get("enabled"));
                addUsage(child, toolStats.get(toolId));
                result.add(child);
            }
            offset += page.size();
            if (page.size() < PAGE_SIZE) {
                break;
            }
        }
        return result;
    }

    private static List<Map<String, Object>> listCollectionTools(String collectionId,
            Map<String, Map<String, Object>> toolStats) {
        List<Map<String, Object>> result = new ArrayList<>();
        int offset = 0;
        while (true) {
            Map<String, Object> page = MCPGateway.listToolsByCollectionIdPage(collectionId, offset, PAGE_SIZE, true);
            Object rawItems = page.get("items");
            if (rawItems instanceof List<?> rows) {
                for (Object row : rows) {
                    if (row instanceof Map<?, ?> map) {
                        String name = stringValue(map.get("name"));
                        String alias = stringValue(map.get("alias"));
                        Map<String, Object> child = new LinkedHashMap<>();
                        child.put("collectionToolId", map.get("collectionToolId"));
                        child.put("toolId", map.get("toolId"));
                        child.put("mcpId", map.get("mcpId"));
                        child.put("toolName", name);
                        child.put("alias", alias.isEmpty() ? name : alias);
                        child.put("description", map.get("description"));
                        child.put("enabled", map.get("enabled"));
                        addUsage(child, toolStats.get(stringValue(map.get("collectionToolId"))));
                        result.add(child);
                    }
                }
            }
            if (!Boolean.TRUE.equals(page.get("hasMore"))) {
                break;
            }
            Object nextOffset = page.get("nextOffset");
            if (!(nextOffset instanceof Number number) || number.intValue() <= offset) {
                break;
            }
            offset = number.intValue();
        }
        return result;
    }

    private static Map<String, Map<String, Object>> statsById(Map<String, Object> stats, String listField,
            String idField) {
        Map<String, Map<String, Object>> result = new LinkedHashMap<>();
        Object rows = stats == null ? null : stats.get(listField);
        if (!(rows instanceof List<?> list)) {
            return result;
        }
        for (Object item : list) {
            if (item instanceof Map<?, ?> row) {
                String id = stringValue(row.get(idField));
                if (!id.isEmpty()) {
                    Map<String, Object> values = new LinkedHashMap<>();
                    row.forEach((key, value) -> values.put(String.valueOf(key), value));
                    result.put(id, values);
                }
            }
        }
        return result;
    }

    private static void addUsage(Map<String, Object> target, Map<String, Object> stats) {
        target.put("totalTransactions", longValue(stats == null ? null : stats.get("totalTransactions")));
        target.put("successCount", longValue(stats == null ? null : stats.get("successCount")));
        target.put("failureCount", longValue(stats == null ? null : stats.get("failureCount")));
        target.put("rawResponseTokenCount", longValue(stats == null ? null : stats.get("rawResponseTokenCount")));
    }

    private static long longValue(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value == null || String.valueOf(value).isBlank()) {
            return 0L;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }
}