package packages.MCPNest.services.java;
import com.eka.middleware.service.DataPipeline;
import com.eka.middleware.service.ServiceUtils;
import mcpnest.core.tools.api.MCPGateway;
import com.eka.middleware.template.SnippetException;
public final class listTools{
	public static final void main(DataPipeline dataPipeline) throws SnippetException{
try {
 java.util.List<?> keywordList = dataPipeline.getAsList("keywords");
    String[] keywords = keywordList == null
            ? null
            : keywordList.stream()
                    .map(String::valueOf)
                    .toArray(String[]::new);
    Integer offset = dataPipeline.getAsInteger("offset");
    Integer limit = dataPipeline.getAsInteger("limit");

    dataPipeline.put("result", MCPGateway.listTools(
            keywords,
            offset,
            limit));

    dataPipeline.put("status", "success");
} catch (Exception e) {
    dataPipeline.clear();
    dataPipeline.put("status", "failed");
    dataPipeline.put("error", e.getMessage());
    throw new SnippetException(dataPipeline, "listTools failed", e);
}
	}


}