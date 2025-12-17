package utils.response;

import io.restassured.path.json.JsonPath;

public class ResponseUtils {
    static public String getValueFromResponse(String response, String key) {
        try {
            return JsonPath.from(response).getString(key);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
