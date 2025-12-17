package trello;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import specs.Specification;
import utils.assertion.Assertion;
import utils.readers.JsonReader;
import utils.readers.PropertyReader;
import utils.response.ResponseUtils;

import static io.restassured.RestAssured.*;

public class TrelloTest {

    private String boardID;
    private String boardName;
    private String listName;
    private String listID;
    private String cardName;
    private String cardID;
    private String checklistName;
    private String checklistID;
    private String itemName;
    private String itemID;

    @BeforeClass
    public void init() {
        RestAssured.baseURI = PropertyReader.getProperty("trelloBaseUri");
    }

    @Test
    public void createBoardTC() {

        Response response = given().spec(Specification.getRequestSpec())
                .queryParam("name", JsonReader.getJsonContent("board_name"))
                .when().post(System.getProperty("boardUrl"))
                .then()
                .log().all()
                .extract().response();

        boardID = ResponseUtils.getValueFromResponse(response.asString(), "id");
        boardName = ResponseUtils.getValueFromResponse(response.asString(), "name");
        int statusCode = response.getStatusCode();

        Assert.assertEquals(boardName, JsonReader.getJsonContent("board_name"));
        Assert.assertNotNull(boardID);
        Assert.assertEquals(statusCode, 200);

    }

    @Test(dependsOnMethods = {"createBoardTC"})
    public void getBoardTC() {

        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", boardID)
                .when().get(System.getProperty("boardUrl") + "/" + "{id}")
                .then().log().all()
                .extract().response();

        int statusCode = response.getStatusCode();

        Assert.assertEquals(boardName, JsonReader.getJsonContent("board_name"));
        Assert.assertEquals(statusCode, 200);
    }

    @Test(dependsOnMethods = {"getBoardTC"})
    public void createListTC() {

        Response response = given().spec(Specification.getRequestSpec())
                .queryParam("name", JsonReader.getJsonContent("list_name"))
                .queryParam("idBoard", boardID)
                .when().post(System.getProperty("listUrl"))
                .then().log().all()
                .extract().response();

        listID = ResponseUtils.getValueFromResponse(response.asString(), "id");
        listName = ResponseUtils.getValueFromResponse(response.asString(), "name");
        int statusCode = response.getStatusCode();

        Assert.assertEquals(listName, JsonReader.getJsonContent("list_name"));
        Assert.assertNotNull(listID);
        Assert.assertEquals(statusCode, 200);

    }

    @Test(dependsOnMethods = {"createListTC"})
    public void getListTC() {

        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", listID)
                .when().get(System.getProperty("listUrl") + "/{id}")
                .then().log().all()
                .extract().response();

        int statusCode = response.getStatusCode();

        Assert.assertEquals(listName, JsonReader.getJsonContent("list_name"));
        Assert.assertEquals(statusCode, 200);

    }

    @Test(dependsOnMethods = {"getListTC"})
    public void createCardTC() {

        Response response = given().spec(Specification.getRequestSpec())
                .queryParam("name", JsonReader.getJsonContent("card_name"))
                .queryParam("idList", listID)
                .when().post(System.getProperty("cardUrl"))
                .then().log().all()
                .extract().response();

        cardID = ResponseUtils.getValueFromResponse(response.asString(), "id");
        cardName = ResponseUtils.getValueFromResponse(response.asString(), "name");
        int statusCode = response.getStatusCode();

        Assert.assertEquals(cardName, JsonReader.getJsonContent("card_name"));
        Assert.assertNotNull(cardID);
        Assert.assertEquals(statusCode, 200);

    }

    @Test(dependsOnMethods = {"createCardTC"})
    public void getCardTC() {

        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", cardID)
                .when().get(System.getProperty("cardUrl") + "/{id}")
                .then().log().all()
                .extract().response();

        int statusCode = response.getStatusCode();

        Assert.assertEquals(cardName, JsonReader.getJsonContent("card_name"));
        Assert.assertNotNull(cardID);
        Assert.assertEquals(statusCode, 200);

    }

    @Test(dependsOnMethods = {"getCardTC"})
    public void createChecklistTC() {

        Response response = given().spec(Specification.getRequestSpec())
                .queryParam("name", JsonReader.getJsonContent("checklist_name"))
                .queryParam("idCard", cardID)
                .when().post(System.getProperty("checklistUrl"))
                .then().spec(Specification.getResponseSpec())
                .extract().response();

        checklistID = ResponseUtils.getValueFromResponse(response.asString(), "id");
        checklistName = ResponseUtils.getValueFromResponse(response.asString(), "name");
        int statusCode = response.getStatusCode();

//        Assert.assertEquals(checklistName, JsonReader.getJsonContent("checklist_name"));
//        Assert.assertNotNull(checklistID);
//        Assert.assertEquals(statusCode, 200);

        Assertion.defaultAssert(checklistName, JsonReader.getJsonContent("checklist_name"), checklistID, statusCode);

    }

    @Test(dependsOnMethods = {"createChecklistTC"})
    public void getChecklistTC() {

        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", checklistID)
                .when().get(System.getProperty("checklistUrl") + "/{id}")
                .then().log().all()
                .extract().response();

        int statusCode = response.getStatusCode();

        Assert.assertEquals(checklistName, JsonReader.getJsonContent("checklist_name"));
        Assert.assertNotNull(checklistID);
        Assert.assertEquals(statusCode, 200);

    }

    @Test(dependsOnMethods = {"getChecklistTC"})
    public void createItemTC() {

        Response response = given().spec(Specification.getRequestSpec())
                .queryParam("name", JsonReader.getJsonContent("checklist_item_name"))
                .pathParams("id", checklistID)
                .when().post(System.getProperty("checklistUrl") + "/{id}/checkItems")
                .then().log().all()
                .extract().response();

        itemID = ResponseUtils.getValueFromResponse(response.asString(), "id");
        itemName = ResponseUtils.getValueFromResponse(response.asString(), "name");
        int statusCode = response.getStatusCode();

        Assert.assertEquals(itemName, JsonReader.getJsonContent("checklist_item_name"));
        Assert.assertNotNull(itemID);
        Assert.assertEquals(statusCode, 200);

    }

    @Test(dependsOnMethods = {"createItemTC"})
    public void getItemsTC() {

        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", checklistID)
                .when().get(System.getProperty("checklistUrl") + "/{id}/checkItems")
                .then().log().all()
                .extract().response();

        int statusCode = response.getStatusCode();

        Assert.assertEquals(itemName, JsonReader.getJsonContent("checklist_item_name"));
        Assert.assertEquals(statusCode, 200);

    }

    @Test(dependsOnMethods = {"getItemsTC"})
    public void deleteItemTc() {
        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("itemId", itemID)
                .pathParams("checklistId", checklistID)
                .when().delete(System.getProperty("checklistUrl") + "/{checklistId}/checkItems/{itemId}")
                .then().log().all()
                .extract().response();
        int statusCode = response.getStatusCode();

        Assert.assertEquals(statusCode, 200);

    }

    @Test(dependsOnMethods = {"deleteItemTc"})
    public void updateChecklistTc() {
        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", checklistID)
                .queryParam("name", JsonReader.getJsonContent("updated_checklist_name"))
                .when().put(System.getProperty("checklistUrl") + "/{id}")
                .then().log().all()
                .extract().response();

        String updatedChecklistName = ResponseUtils.getValueFromResponse(response.asString(), "name");
        int statusCode = response.getStatusCode();

        Assert.assertEquals(updatedChecklistName, JsonReader.getJsonContent("updated_checklist_name"));
        Assert.assertEquals(statusCode, 200);

    }

    @Test(dependsOnMethods = {"updateChecklistTc"})
    public void deleteChecklistTc() {
        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", checklistID)
                .when().delete(System.getProperty("checklistUrl") + "/{id}")
                .then().log().all()
                .extract().response();
        int statusCode = response.getStatusCode();

        Assert.assertEquals(statusCode, 200);
    }

    @Test(dependsOnMethods = {"deleteChecklistTc"})
    public void updateCardTc() {

        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", cardID)
                .queryParam("name", JsonReader.getJsonContent("updated_card_name"))
                .when().put(System.getProperty("cardUrl") + "/{id}")
                .then().log().all()
                .extract().response();

        String updatedCardName = ResponseUtils.getValueFromResponse(response.asString(), "name");
        int statusCode = response.getStatusCode();

        Assert.assertEquals(updatedCardName, JsonReader.getJsonContent("updated_card_name"));
        Assert.assertEquals(statusCode, 200);
    }

    @Test(dependsOnMethods = {"updateCardTc"})
    public void deleteCardTc() {
        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", cardID)
                .when().delete(System.getProperty("cardUrl") + "/{id}")
                .then().log().all()
                .extract().response();
        int statusCode = response.getStatusCode();
        Assert.assertEquals(statusCode, 200);
    }

    @Test(dependsOnMethods = {"deleteCardTc"})
    public void updateListWithClosedTc() {

        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", listID)
                .queryParam("closed", true)
                .queryParam("name", JsonReader.getJsonContent("updated_list_name"))
                .when().put(System.getProperty("listUrl") + "/{id}")
                .then().log().all()
                .extract().response();

        String updatedListName = ResponseUtils.getValueFromResponse(response.asString(), "name");
        int statusCode = response.getStatusCode();

        Assert.assertEquals(updatedListName, JsonReader.getJsonContent("updated_list_name"));
        Assert.assertEquals(statusCode, 200);
    }

    @Test(dependsOnMethods = {"updateListWithClosedTc"})
    public void deleteListTc() {
        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", listID)
                .when().delete(System.getProperty("listUrl") + "/{id}")
                .then().log().all()
                .extract().response();
        int statusCode = response.getStatusCode();
        Assert.assertEquals(statusCode, 200);
    }

    @Test(dependsOnMethods = {"deleteListTc"})
    public void updateBoardTc() {
        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", boardID)
                .queryParam("name", JsonReader.getJsonContent("updated_board_name"))
                .when().put(System.getProperty("boardUrl") + "/{id}")
                .then().log().all()
                .extract().response();

        String updatedBoardName = ResponseUtils.getValueFromResponse(response.asString(), "name");
        int statusCode = response.getStatusCode();

        Assert.assertEquals(updatedBoardName, JsonReader.getJsonContent("updated_board_name"));
        Assert.assertEquals(statusCode, 200);
    }

    @Test(dependsOnMethods = {"updateBoardTc"})
    public void deleteBoardTc() {
        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", boardID)
                .when().delete(System.getProperty("boardUrl") + "/{id}")
                .then().log().all()
                .extract().response();
        int statusCode = response.getStatusCode();
        Assert.assertEquals(statusCode, 200);
    }


    //InValid Scenario


    @Test
    public void CreateBoardWithoutKeyTC() {

        Response response = given().header("Content-Type", "application/json")
                .queryParam("token", System.getProperty("trelloToken"))
                .queryParam("key", "")
                .queryParam("name", JsonReader.getJsonContent("board_name"))
                .when().post(System.getProperty("boardUrl"))
                .then().log().body()
                .extract().response();

        int statusCode = response.getStatusCode();
        String body = response.body().asString();
        Assert.assertEquals(statusCode, 401);
        Assert.assertTrue(body.contains("invalid key"));


    }

    @Test
    public void createBoardWithInvalidTokenTC() {

        Response response = given().header("Content-Type", "application/json")
                .queryParam("token", "invalidToken")
                .queryParam("key", System.getProperty("trelloKey"))
                .queryParam("name", JsonReader.getJsonContent("board_name"))
                .when().post(System.getProperty("boardUrl"))
                .then().log().body()
                .extract().response();

        int statusCode = response.getStatusCode();
        String body = response.body().asString();
        Assert.assertEquals(statusCode, 401);
        Assert.assertTrue(body.contains("invalid app token"));


    }

    @Test(dependsOnMethods = {"getChecklistTC"})
    public void inValidCreateItemWithoutNameTC() {

        Response response = given().spec(Specification.getRequestSpec())
                .queryParam("name", "")
                .pathParams("id", checklistID)
                .when().post(System.getProperty("checklistUrl") + "/{id}/checkItems")
                .then().log().body()
                .extract().response();


        int statusCode = response.getStatusCode();
        String body = response.body().asString();
        Assert.assertEquals(statusCode, 400);
        Assert.assertTrue(body.contains("invalid value for name"));

    }

    @Test(dependsOnMethods = {"createListTC"})
    public void deleteOpenListTc() {
        Response response = given().spec(Specification.getRequestSpec())
                .pathParams("id", listID)
                .when().delete(System.getProperty("listUrl") + "/{id}")
                .then().log().body()
                .extract().response();
        int statusCode = response.getStatusCode();
        String body = response.body().asString();
        Assert.assertEquals(statusCode, 400);
        Assert.assertTrue(body.contains("Cannot delete open list"));
    }

}
