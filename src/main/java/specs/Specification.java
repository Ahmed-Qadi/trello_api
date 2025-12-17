package specs;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;


public class Specification {

    static RequestSpecification requestSpecification;
    static ResponseSpecification responseSpecification;

    public static RequestSpecification getRequestSpec() {
        requestSpecification = new RequestSpecBuilder()
                .addHeader("Content-Type", "application/json")
                .addQueryParam("token", System.getProperty("trelloToken"))
                .addQueryParam("key", System.getProperty("trelloKey"))
                .build();
        return requestSpecification;
    }

    public static ResponseSpecification getResponseSpec() {
        responseSpecification = new ResponseSpecBuilder()
                .log(LogDetail.BODY)
                .build();
        return responseSpecification;

    }
}
