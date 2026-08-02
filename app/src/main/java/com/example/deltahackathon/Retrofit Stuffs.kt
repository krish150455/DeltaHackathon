package com.example.deltahackathon

import okhttp3.MultipartBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface DTeamsApi{

    @POST("/login")
    suspend fun googleLoginUser(@Body req: LoginRequest): LoginResponse

    @POST("/devices")
    suspend fun sendFCMToken(@Body req: DeviceRequest,@Header("Authorization") token:String)

    @GET("/users")
    suspend fun getUsers(@Header("Authorization") token:String): List<User>

    @POST("/team")
    suspend fun createTeam(@Body req:TeamRequest,@Header("Authorization") token:String): Team

    @GET("/team")
    suspend fun getTeams(@Header("Authorization") token:String): List<Team>

    @POST("/channel")
    suspend fun createChannel(@Body req:ChannelRequest,@Header("Authorization") token:String): Channel

    @GET("/channel/{team_id}")
    suspend fun getChannels(@Path("team_id") teamId:Int,@Header("Authorization") token:String): List<Channel>

    @POST("/team/members/{team_id}")
    suspend fun addMembers(@Path("team_id") teamId:Int,@Body req:TeamMemberRequest,@Header("Authorization") token:String)

    @DELETE("/team/members/{team_id}/{user_id}")
    suspend fun removeMember(@Path("team_id") teamId:Int, @Path("user_id") userId:Int, @Header("Authorization") token:String)

    @GET("/team/members/{team_id}")
    suspend fun getMembers(@Path("team_id") teamId:Int,@Header("Authorization") token:String): List<TeamMember>

    @GET("/private/messages/{id}")
    suspend fun getPrivateMessages(@Path("id") id:Int,@Header("Authorization") token:String): List<PrivateMessage>

    @GET("/channel/messages/{channel_id}")
    suspend fun getChannelMessages(@Path("channel_id") channelId:Int,@Header("Authorization") token:String): List<ChannelMessage>

    @Multipart
    @POST("/upload/{mediatype}")
    suspend fun uploadFile(@Path("mediatype") mediaType:String, @Part file: MultipartBody.Part, @Header("Authorization") token:String): MediaResponse

    @POST("rtc/token")
    suspend fun getRTCToken(@Body req: TokenRequest): TokenResponse
}

object RetrofitInstance {
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.72.241.176:8000/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: DTeamsApi = retrofit.create(DTeamsApi::class.java)
}
