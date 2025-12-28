package rahulShetty.TestCases;

import static io.restassured.RestAssured.*;

import java.io.File;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.specification.RequestSpecification;
import rahulShetty.pojo.CreateOrderRequest;
import rahulShetty.pojo.LoginRequest;
import rahulShetty.pojo.LoginResponse;

public class EcomAPIFlow {

	public static void main (String[] args) {
		
		RequestSpecification loginbaseRequest = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com").setContentType(ContentType.JSON).build();
		
		LoginRequest loginRequestBody = new LoginRequest();
		loginRequestBody.setUserEmail("karthicktraining@gmail.com");
		loginRequestBody.setUserPassword("Test@123");

		RequestSpecification loginRequest = given().log().all().spec(loginbaseRequest).body(loginRequestBody);
		LoginResponse loginResponse = loginRequest.when().log().all().post("/api/ecom/auth/login")
							.then().log().all().extract().response().as(LoginResponse.class);
		
		String token = loginResponse.getToken();
		String userId = loginResponse.getUserId();
		
		System.out.println("token is " + token);
		System.out.println("userId is " + userId);
		
		// Add Product
		
		RequestSpecification addProductBaseRequset = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com")
				.addHeader("Authorization", token).build();
		
		RequestSpecification addProductRequest = given().log().all().spec(addProductBaseRequset).param("productName", "Car")
				.param("productAddedBy", userId).param("productCategory", "toy").param("productSubCategory", "vehicle")
				.param("productPrice", "500").param("productDescription","Die cast toy").param("productFor", "Kids")
				.multiPart("productImage",new File("//users//karthick-9046//Downloads//uploads//animal.png"));
		
		String addProductResponse = addProductRequest.when().log().all().post("/api/ecom/product/add-product")
		.then().log().all().extract().asString();
		
		System.out.println("addProductResponse is " + addProductResponse);
		
		JsonPath js = new JsonPath(addProductResponse) ;
		String productId = js.get("productId");
		System.out.println("productId is " + productId);
		
		//Create order
		
		RequestSpecification createOrderBaseRequest = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com")
				.addHeader("Authorization", token).setContentType(ContentType.JSON).build();
		
		CreateOrderRequest createOrderRequestBody = new  CreateOrderRequest();
		createOrderRequestBody.setCountry("India");
		createOrderRequestBody.setProductOrderedId(productId);
		
		
		RequestSpecification createOrderRequest = given().log().all().spec(createOrderBaseRequest).body(createOrderRequestBody);
		
		String createOrderResponse = createOrderRequest.when().post("/api/ecom/order/create-order")
		.then().log().all().extract().response().asString();
		
		System.out.println("createOrderResponse is " + createOrderResponse);

		//Delete Product
		
		RequestSpecification removeProductBaseRequest = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com")
				.addHeader("Authorization", token).build();
		
		RequestSpecification removeProductRequest = given().log().all().spec(removeProductBaseRequest).pathParam("productId", productId);
		String removeProductResponse = removeProductRequest.when().log().all().delete("/api/ecom/product/delete-product/{productId}")
		.then().log().all().extract().asString();
		
		System.out.println("removeProductResponse is " + removeProductResponse);
		
		
		
		
	}

}
