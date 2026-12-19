package com.qaautomation.tests.backend;

import com.qaautomation.api.BookStoreApiClient;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.List;
import java.util.UUID;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class BookStoreApiTest {

    private final BookStoreApiClient bookStoreApi = new BookStoreApiClient();
    private String userId;
    private String token;

    @Test
    public void shouldCreateAuthenticateAndManageBookCollection() {
        createAuthenticatedTestUser();

        Response booksResponse = bookStoreApi.getBooks();
        assertEquals(booksResponse.statusCode(), 200, "Book listing should return 200");
        List<String> availableIsbns = booksResponse.jsonPath().getList("books.isbn", String.class);
        assertNotNull(availableIsbns, "Book listing should contain ISBNs");
        assertTrue(availableIsbns.size() >= 2, "At least two books are required for replacement");
        String originalIsbn = availableIsbns.get(0);
        String replacementIsbn = availableIsbns.get(1);

        Response addBookResponse = bookStoreApi.addBook(userId, token, originalIsbn);
        assertEquals(addBookResponse.statusCode(), 201, "Adding a book should return 201");
        assertTrue(
                addBookResponse.jsonPath().getList("books.isbn", String.class).contains(originalIsbn),
                "Add response should contain the selected book");

        Response afterAddResponse = bookStoreApi.getUser(userId, token);
        assertEquals(afterAddResponse.statusCode(), 200, "User lookup should return 200");
        List<String> collectionAfterAdd = afterAddResponse.jsonPath().getList("books.isbn", String.class);
        assertTrue(collectionAfterAdd.contains(originalIsbn), "User collection should contain the added book");

        Response replaceBookResponse =
                bookStoreApi.replaceBook(userId, token, originalIsbn, replacementIsbn);
        assertEquals(replaceBookResponse.statusCode(), 200, "Replacing a book should return 200");
        assertTrue(
                replaceBookResponse.jsonPath().getList("books.isbn", String.class).contains(replacementIsbn),
                "Replace response should contain the replacement book");

        Response afterReplaceResponse = bookStoreApi.getUser(userId, token);
        assertEquals(afterReplaceResponse.statusCode(), 200, "User lookup after replacement should return 200");
        List<String> collectionAfterReplace = afterReplaceResponse.jsonPath().getList("books.isbn", String.class);
        assertTrue(collectionAfterReplace.contains(replacementIsbn));
        assertFalse(collectionAfterReplace.contains(originalIsbn));

        Response removeBookResponse = bookStoreApi.removeBook(userId, token, replacementIsbn);
        assertEquals(removeBookResponse.statusCode(), 204, "Removing a book should return 204");

        Response afterRemoveResponse = bookStoreApi.getUser(userId, token);
        assertEquals(afterRemoveResponse.statusCode(), 200, "User lookup after removal should return 200");
        List<String> collectionAfterRemove = afterRemoveResponse.jsonPath().getList("books.isbn", String.class);
        assertFalse(collectionAfterRemove.contains(replacementIsbn));
    }

    @Test
    public void shouldRejectAddingBookWithoutAuthorizationToken() {
        createAuthenticatedTestUser();
        String availableIsbn = getAvailableIsbn();

        Response response = bookStoreApi.addBookWithoutToken(userId, availableIsbn);

        assertEquals(response.statusCode(), 401, "Adding a book without a token should return 401");
        assertEquals(response.jsonPath().getString("message"), "User not authorized!");
    }

    @Test
    public void shouldRejectAddingUnavailableIsbn() {
        createAuthenticatedTestUser();
        String unavailableIsbn = "0000000000000";
        Response booksResponse = bookStoreApi.getBooks();
        assertEquals(booksResponse.statusCode(), 200, "Book listing should return 200");
        List<String> availableIsbns = booksResponse.jsonPath().getList("books.isbn", String.class);
        assertNotNull(availableIsbns, "Book listing should contain ISBNs");
        assertFalse(availableIsbns.contains(unavailableIsbn), "The test ISBN must not exist in the catalog");

        Response response = bookStoreApi.addBook(userId, token, unavailableIsbn);

        assertEquals(response.statusCode(), 400, "An unavailable ISBN should return 400");
        assertEquals(response.jsonPath().getString("message"), "ISBN supplied is not available in Books Collection!");
    }

    @Test
    public void shouldRejectAddingDuplicateBookToCollection() {
        createAuthenticatedTestUser();
        String availableIsbn = getAvailableIsbn();

        Response firstAddResponse = bookStoreApi.addBook(userId, token, availableIsbn);
        assertEquals(firstAddResponse.statusCode(), 201, "The first add should return 201");

        Response duplicateAddResponse = bookStoreApi.addBook(userId, token, availableIsbn);

        assertEquals(duplicateAddResponse.statusCode(), 400, "Adding the same book twice should return 400");
        assertEquals(
                duplicateAddResponse.jsonPath().getString("message"),
                "ISBN already present in the User's Collection!");
    }

    private void createAuthenticatedTestUser() {
        String uniqueSuffix = UUID.randomUUID().toString().replace("-", "");
        String username = "qa_user_" + uniqueSuffix;
        String password = "Qa!1" + uniqueSuffix;

        Response createUserResponse = bookStoreApi.createUser(username, password);
        assertEquals(createUserResponse.statusCode(), 201, "User creation should return 201");
        assertEquals(createUserResponse.jsonPath().getString("username"), username);
        userId = createUserResponse.jsonPath().getString("userID");
        assertNotNull(userId, "Created user response should contain a user ID");

        Response tokenResponse = bookStoreApi.generateToken(username, password);
        assertEquals(tokenResponse.statusCode(), 200, "Token generation should return 200");
        assertEquals(tokenResponse.jsonPath().getString("status"), "Success");
        token = tokenResponse.jsonPath().getString("token");
        assertNotNull(token, "Token response should contain an access token");
    }

    private String getAvailableIsbn() {
        Response booksResponse = bookStoreApi.getBooks();
        assertEquals(booksResponse.statusCode(), 200, "Book listing should return 200");
        List<String> availableIsbns = booksResponse.jsonPath().getList("books.isbn", String.class);
        assertNotNull(availableIsbns, "Book listing should contain ISBNs");
        assertFalse(availableIsbns.isEmpty(), "At least one book is required");
        return availableIsbns.get(0);
    }

    @AfterMethod(alwaysRun = true)
    public void deleteCreatedUser() {
        if (userId != null && token != null) {
            Response deleteUserResponse = bookStoreApi.deleteUser(userId, token);
            assertEquals(deleteUserResponse.statusCode(), 204, "Test user cleanup should return 204");
            userId = null;
            token = null;
        }
    }
}
