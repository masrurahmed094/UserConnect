package com.userconnect.frontend.api;

import com.userconnect.frontend.model.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    // Retrieves all users from the backend
    @GET("api/users")
    Call<List<User>> getAllUsers();

    // Retrieves a single user by their ID
    @GET("api/users/{id}")
    Call<User> getUserById(@Path("id") Long id);

    // Creates a new user
    @POST("api/users")
    Call<User> createUser(@Body User user);

    // Updates an existing user
    @PUT("api/users/{id}")
    Call<User> updateUser(@Path("id") Long id, @Body User user);

    // Deletes a user
    @DELETE("api/users/{id}")
    Call<Void> deleteUser(@Path("id") Long id);
}