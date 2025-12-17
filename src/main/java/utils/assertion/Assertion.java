package utils.assertion;

import junit.framework.Assert;
import utils.readers.JsonReader;

public class Assertion {


    public static void defaultAssert(String actualName, String expectedName, String responseID, int statusCode) {

        Assert.assertEquals(actualName, expectedName);
        Assert.assertNotNull(responseID);
        Assert.assertEquals(statusCode, 200);
    }

}
