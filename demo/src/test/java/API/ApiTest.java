package API;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
// import com.aventstack.extentreports.markuputils.ExtentColor;
import com.google.gson.JsonObject;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import java.io.IOException;

import utils.ExtentListener;
// import utils.ExtentListener;
import utils.JsonUtils;
// import utils.TestListener;
@Listeners(ExtentListener.class)
public class ApiTest {
    String baseApi = "https://petstore.swagger.io/v2";
    // String storeApi = "https://petstore.swagger.io/v2/store/inventory";
    @DataProvider(name = "invalidUserIds")
    public Object[][] invalidUserIds() {
        return new Object[][] {
            {"6@#$$dfg", 500},
            {"seshu@123", 500}
        };
    }
    @Test (invocationCount = 10 )
    public void verifyAPI() {
        // get the status code 
        String api = "http://www.orangehrm.com/";
        System.out.println( RestAssured.given().get(api).getStatusCode());
    }
    @Test
    public void getPetApiTest(){
        String api = baseApi + "/pet/findByStatus?status=available";
        System.out.println( RestAssured.given().get(api).getStatusCode());
    }
    @Test
    public void postPetApiTest(){
        String body = "{\r\n" + //
                        "  \"id\": 0,\r\n" + //
                        "  \"category\": {\r\n" + //
                        "    \"id\": 0,\r\n" + //
                        "    \"name\": \"string\"\r\n" + //
                        "  },\r\n" + //
                        "  \"name\": \"doggie\",\r\n" + //
                        "  \"photoUrls\": [\r\n" + //
                        "    \"string\"\r\n" + //
                        "  ],\r\n" + //
                        "  \"tags\": [\r\n" + //
                        "    {\r\n" + //
                        "      \"id\": 0,\r\n" + //
                        "      \"name\": \"string\"\r\n" + //
                        "    }\r\n" + //
                        "  ],\r\n" + //
                        "  \"status\": \"available\"\r\n" + //
                        "}";
        String api = baseApi + "/pet";
        RequestSpecification request = RestAssured.given();
        request.header("Content-Type","application/json");
        System.out.println( request.body(body).post(api).getStatusCode());
    }
    @Test
    public void getStoreApiTest(){
        String api = baseApi + "/store/inventory";
        System.out.println( RestAssured.given().get(api).getStatusCode());
    }
    @Test
    public void postStoreApiTest(){
            String body ="{\r\n" + //
                                "  \"id\": 0,\r\n" + //
                                "  \"petId\": 0,\r\n" + //
                                "  \"quantity\": 0,\r\n" + //
                                "  \"shipDate\": \"2026-11-25T05:40:50.964Z\",\r\n" + //
                                "  \"status\": \"placed\",\r\n" + //
                                "  \"complete\": true\r\n" + //
                                "}";
        String api = baseApi + "/store/order";
        RequestSpecification request = RestAssured.given();
        request.header("Content-Type","application/json");
        System.out.println( request.body(body).post(api).getStatusCode());
    }
    @Test
    public void GetStoreIdApi(){
        String api = baseApi + "/store/order/3";
        System.out.println( RestAssured.given().get(api).getStatusCode());
    }
    @Test
    public void DeleteStoreIdApi(){
        String api = baseApi + "/store/order/2";
        System.out.println( RestAssured.given().delete(api).getStatusCode());
        // System.out.println(RestAssured.)
    }
    @Test
    public void putUserUpdate(){
        String body = "{\r\n" + //
                        "  \"id\": 4,\r\n" + //
                        "  \"username\": \"string\",\r\n" + //
                        "  \"firstName\": \"string\",\r\n" + //
                        "  \"lastName\": \"string\",\r\n" + //
                        "  \"email\": \"string\",\r\n" + //
                        "  \"password\": \"string\",\r\n" + //
                        "  \"phone\": \"string\",\r\n" + //
                        "  \"userStatus\": 0\r\n" + //
                        "}";
        String api = baseApi + "/user/dsp";
        RequestSpecification request = RestAssured.given();
        request.header("Content-Type","application/json");
        int code = request.body(body).put(api).getStatusCode();
        Assert.assertEquals(code, 200);
    }
    @Test
    public void putInvaildUserId(){
        String body = "{\r\n" + //
                        "  \"id\": seshu,\r\n" + //
                        "  \"username\": \"string\",\r\n" + //
                        "  \"firstName\": \"string\",\r\n" + //
                        "  \"lastName\": \"string\",\r\n" + //
                        "  \"email\": \"string\",\r\n" + //
                        "  \"password\": \"string\",\r\n" + //
                        "  \"phone\": \"string\",\r\n" + //
                        "  \"userStatus\": 0\r\n" + //
                        "}";
        String api = baseApi + "/user/dsp";
        RequestSpecification request = RestAssured.given();
        request.header("Content-Type","application/json");
        int code = request.body(body).put(api).getStatusCode();
        Assert.assertEquals(code, 400);
    }
    @Test(dataProvider = "invalidUserIds")
    public void putIncorrectFormatUserId(String userId, int expectedStatus) throws IOException {
        JsonObject body = JsonUtils.readJsonFile("payload/User.json");
        JsonUtils.updateJsonValue(body, "id", userId);
        String api = baseApi + "/user/dsp";
        RequestSpecification request = RestAssured.given();
        request.header("Content-Type","application/json");
        int code = request.body(body.toString()).put(api).getStatusCode();
        Assert.assertEquals(code, expectedStatus);
    }
    // @DataProvider(name ="userid")
    // public Object[][] useridData(){
    //     return new Object[][] {
    //         {"id","123456"},
    //         {"id",""},
    //         {"id",null}
    //     };
    // }
    // @Test(dataProvider = "userid")
    // public void putUpdateUserWithValiduserid(String key , String value){
    //     String Api = baseApi + "/user/Dsp";
    //     ExtentListener.LOG(Api);
    //     JsonObject body = JsonUtils.readJsonFile("payload/User.json");
    //     JsonUtils.updateJson(body,key,value);
    //     RequestSpecification request = RestAssured.given();
    //     request.header("Content-Type", "application/json");
    //     ExtentListener.LOG(body.toString());
    //     int code = request.body(body).put(Api).getStatusCode();
    //     ExtentListener.LOG("Api Response code "+code);
    //     Assert.assertEquals(code, 200);
    // }


    @Test 
    public void samole(ITestContext content){
        content.setAttribute("code", 200);
    }

    @Test(dependsOnMethods = "samole") 
    public void samol1e(ITestContext content){
        int code = (int) content.getAttribute("code");
        System.out.println(code);
        
    }
}