package com.example.deltahackathon

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.deltahackathon.DTeamsViewmodel.PreferencesKeys.ID
import com.example.deltahackathon.DTeamsViewmodel.PreferencesKeys.TOKEN
import com.example.deltahackathon.DTeamsViewmodel.PreferencesKeys.USERNAME
import com.google.gson.Gson
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import retrofit2.HttpException
import java.io.File
import java.io.FileOutputStream
import kotlin.jvm.java
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
class DTeamsViewmodel(application: Application) : AndroidViewModel(application) {

    //CREATING DATASTORE FOR JWT TOKEN STORAGE AND CURRENT USER STORAGE
    val Context.userPreferencesStore: DataStore<Preferences> by preferencesDataStore(name = "token")

    object PreferencesKeys {
        val TOKEN = stringPreferencesKey("token")
        val USERNAME = stringPreferencesKey("username")
        val ID = intPreferencesKey("id")
    }

    val token: StateFlow<String> = application.userPreferencesStore.data.map{
            preferences -> preferences[TOKEN] ?: ""
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),"")
    val username: StateFlow<String> = application.userPreferencesStore.data.map{
            preferences -> preferences[USERNAME] ?: ""
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),"")
    val id: StateFlow<Int> = application.userPreferencesStore.data.map{
            preferences -> preferences[ID] ?: 0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),0)


    suspend fun updateUser(username:String,id:Int){
        application.userPreferencesStore.edit { preferences ->
            preferences[PreferencesKeys.USERNAME] = username
        }
        application.userPreferencesStore.edit { preferences ->
            preferences[PreferencesKeys.ID] = id
        }
    }
    suspend fun updateToken(token: String) { //updating
        application.userPreferencesStore.edit { preferences ->
            preferences[PreferencesKeys.TOKEN] = token
        }
    }

    suspend fun deleteToken() { //deleting
        application.userPreferencesStore.edit { preferences ->
            preferences[PreferencesKeys.TOKEN] = ""
        }
    }
    suspend fun deleteUser() { //deleting
        application.userPreferencesStore.edit { preferences ->
            preferences[PreferencesKeys.USERNAME] = ""
        }
        application.userPreferencesStore.edit { preferences ->
            preferences[PreferencesKeys.ID] = 0
        }
    }

    //DECLARING ROOM DB
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "teams.db"
    ).fallbackToDestructiveMigration(true).build()


    //WEBSOCKETS
    val webSocketManaging = WebSocketManaging()

    fun connectWS() {
        webSocketManaging.connect(token.value)
        sendDelivered()
    }

    fun disconnectWS() {
        webSocketManaging.disconnect()
    }

    private val gson = Gson()

    private val _typing = MutableStateFlow(TypingResponse(sender_id = 0,time = System.currentTimeMillis()))

    val typing = _typing.asStateFlow()

    init{
        viewModelScope.launch{
            webSocketManaging.events.collect{ event ->

                when(event.event){

                    "status"->{
                        val info=gson.fromJson(event.data,StatusResponse::class.java)
                        db.usersDao().updateStatus(info.user_id,info.is_online)
                    }

                    "typing"->{
                        val info=gson.fromJson(event.data,TypingResponse::class.java)
                        _typing.value=TypingResponse(info.sender_id,System.currentTimeMillis())
                    }

                    "pmessage"->{
                        val info=gson.fromJson(event.data,PrivateMessage::class.java)
                        db.privateMessagesDao().insertMessages(listOf(info))
                    }

                    "cmessage"->{
                        val info=gson.fromJson(event.data,ChannelMessage::class.java)
                        db.channelMessagesDao().insertMessages(listOf(info))
                    }

                    "delivered"->{
                        val info=gson.fromJson(event.data,DeliveredResponse::class.java)
                        db.privateMessagesDao().updateDelivered(info.receiver_id,id.value)
                    }

                    "read"->{
                        val info=gson.fromJson(event.data,ReadResponse::class.java)
                        db.privateMessagesDao().updateRead(info.reader_id,id.value)
                    }

                    "pdelete"->{
                        val info=gson.fromJson(event.data,DeleteResponse::class.java)
                        db.privateMessagesDao().deleteMessage(info.message_id)
                    }

                    "cdelete"->{
                        val info=gson.fromJson(event.data,DeleteResponse::class.java)
                        db.channelMessagesDao().deleteMessage(info.message_id)
                    }

                    "pin"->{
                        val info=gson.fromJson(event.data,PinResponse::class.java)
                        db.channelMessagesDao().updatePinned(info.message_id,info.is_pinned)
                    }
                    "pedit" -> {
                        val info = gson.fromJson(event.data, PrivateMessage::class.java)
                        db.privateMessagesDao().editMessage(info.id, info.content ?: "")
                    }
                    "cedit" -> {
                        val info = gson.fromJson(event.data, ChannelMessage::class.java)
                        db.channelMessagesDao().editMessage(info.id, info.content ?: "")
                    }
                }
            }
        }
    }

    fun sendTyping(receiverId:Int){
        webSocketManaging.sendTyping(receiverId)
    }

    fun sendDelivered(){
        webSocketManaging.sendDelivered()
    }

    fun sendRead(senderId:Int){
        webSocketManaging.sendRead(senderId)
    }

    fun sendPMessage(request:PMessageRequest){
        webSocketManaging.sendPMessage(request)
    }

    fun deletePMessage(messageId:Int){
        webSocketManaging.sendPDelete(messageId)
    }

    fun sendCMessage(request:CMessageRequest){
        webSocketManaging.sendCMessage(request)
    }

    fun pinMessage(messageId:Int){
        webSocketManaging.sendPin(messageId)
    }

    fun deleteCMessage(messageId:Int){
        webSocketManaging.sendCDelete(messageId)
    }

    fun editPMessage(messageId: Int, content: String) {
        webSocketManaging.editPMessage(messageId, content)
    }

    fun editCMessage(messageId: Int, content: String) {
        webSocketManaging.editCMessage(messageId, content)
    }


    //LOGIN ERROR STUFFS
    var authError by mutableStateOf("")
    var logout by mutableStateOf(false)
    var error by mutableStateOf(false)
    var logoutDone by mutableStateOf(false)

    fun googleLogin(idToken:String){
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.googleLoginUser(LoginRequest(idToken))
                updateUser(response.username,response.id)
                updateToken(response.token)
            }
            catch(e: HttpException){
                val error = e.response()?.errorBody()?.string()
                authError=Gson().fromJson(error, ErrorResponse::class.java).detail
            }
            catch(e: Exception){
                Log.d("ERROR1","${e}")
                authError =  "Network Error"
            }
        }
    }

    fun errorLogoutHandling(){
        viewModelScope.launch {
            destroyAgora()
            disconnectWS()
            deleteToken()
            deleteUser()
            logoutDone=true
        }
    }

    fun sendFCM(tokie:String){
        val token = token.value
        viewModelScope.launch {
            try {
                RetrofitInstance.api.sendFCMToken(req= DeviceRequest(tokie),token="Bearer ${token}")
            }
            catch(e: HttpException){
                if (e.code()==401){
                    errorLogoutHandling()
                    error=true
                }
            }
            catch(e: Exception){
                e.printStackTrace()
            }
        }
    }

    //USERS

    val UIUsers: StateFlow<List<User>> = id.flatMapLatest { userId -> db.usersDao().getUsers(userId) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun syncUsers() {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getUsers("Bearer ${token.value}")
                db.usersDao().insertUsers(response)
            }
            catch (e: HttpException) {
                if (e.code() == 401) {
                    errorLogoutHandling()
                    error = true
                }
            }
            catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getUser(userId: Int): Flow<User> {
        return db.usersDao().getUser(userId)
    }

    //TEAMS

    val UITeams: StateFlow<List<Team>> = db.teamsDao().getTeams().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun syncTeams() {
        viewModelScope.launch {
            try {
                db.teamsDao().clear()
                db.teamsDao().insertTeams(RetrofitInstance.api.getTeams("Bearer ${token.value}"))
            }
            catch(e: HttpException){
                if(e.code()==401){
                    errorLogoutHandling()
                    error=true
                }
            }
            catch(e: Exception){
                e.printStackTrace()
            }
        }
    }
    var teamDone by mutableStateOf(false)

    fun createTeam(name: String, members: List<Int>){
        viewModelScope.launch {
            try {
                val team = RetrofitInstance.api.createTeam(
                    TeamRequest(name),
                    "Bearer ${token.value}"
                )

                RetrofitInstance.api.addMembers(
                    team.id,
                    TeamMemberRequest(members),
                    "Bearer ${token.value}"
                )

                syncTeams()
                teamDone = true
            }
            catch(e: HttpException){
                if(e.code()==401){
                    errorLogoutHandling()
                    error=true
                }
            }
            catch(e: Exception){
                e.printStackTrace()
            }

        }
    }

    //CHANNELS

    //CHANNELS

    val currentTeamId = MutableStateFlow(0)

    fun updateCurrentTeam(teamId:Int){
        currentTeamId.value=teamId
    }

    val currentChannelId = MutableStateFlow(0)
    val currentChannel = currentChannelId.asStateFlow()

    val UIChannels: StateFlow<List<Channel>> = currentTeamId.flatMapLatest { teamId -> db.channelsDao().getChannels(teamId) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun syncChannels(teamId:Int){
        viewModelScope.launch{
            try{
                db.channelsDao().clear()
                db.channelsDao().insertChannels(RetrofitInstance.api.getChannels(teamId,"Bearer ${token.value}"))
            }
            catch(e:HttpException){
                if(e.code()==401){
                    errorLogoutHandling()
                    error=true
                }
            }
            catch(e:Exception){
                e.printStackTrace()
            }
        }
    }

    fun createChannel(name: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.createChannel(
                    ChannelRequest(
                        team_id = currentTeamId.value,
                        name = name
                    ),
                    "Bearer ${token.value}"
                )

                db.channelsDao().insertChannels(listOf(response))

                // Refresh from backend
                syncChannels(currentTeamId.value)
            }
            catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getChannel(channelId:Int):Flow<Channel>{
        return db.channelsDao().getChannel(channelId)
    }

    //TEAM MEMBERS

    val currentMembersTeamId = MutableStateFlow(0)

    fun updateCurrentMembersTeamId(teamId:Int){
        currentMembersTeamId.value=teamId
    }

    val UIMembers: StateFlow<List<TeamMember>> = currentMembersTeamId.flatMapLatest { teamId -> db.teamMembersDao().getMembers(teamId) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val UINonMembers: StateFlow<List<User>> = currentMembersTeamId.flatMapLatest { teamId -> db.teamMembersDao().getNonMembers(teamId) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun syncMembers(teamId:Int){
        viewModelScope.launch{
            try{
                db.teamMembersDao().clearMembers(teamId)
                db.teamMembersDao().insertMembers(RetrofitInstance.api.getMembers(teamId,"Bearer ${token.value}"))
            }
            catch(e:HttpException){
                if(e.code()==401){
                    errorLogoutHandling()
                    error=true
                }
            }
            catch(e:Exception){
                e.printStackTrace()
            }
        }
    }

    fun addMembers(teamId:Int,userIds:List<Int>){
        viewModelScope.launch{
            try{
                RetrofitInstance.api.addMembers(teamId,TeamMemberRequest(userIds),"Bearer ${token.value}")
                syncMembers(teamId)
            }
            catch(e:HttpException){
                if(e.code()==401){
                    errorLogoutHandling()
                    error=true
                }
            }
            catch(e:Exception){
                e.printStackTrace()
            }
        }
    }

    fun removeMember(teamId:Int,userId:Int){
        viewModelScope.launch{
            try{
                RetrofitInstance.api.removeMember(teamId,userId,"Bearer ${token.value}")
                syncMembers(teamId)
            }
            catch(e:HttpException){
                if(e.code()==401){
                    errorLogoutHandling()
                    error=true
                }
            }
            catch(e:Exception){
                e.printStackTrace()
            }
        }
    }

    //PRIVATE MESSAGES

    private val currentChatId = MutableStateFlow(0)

    fun updateCurrentChat(id:Int){
        currentChatId.value=id
    }

    val UIPrivateMessages: StateFlow<List<PMessageWithReply>> = currentChatId.flatMapLatest { chatId -> db.privateMessagesDao().getMessages(id.value,chatId) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun syncPrivateMessages(userId:Int){
        viewModelScope.launch{
            try{
                db.privateMessagesDao().clear()
                db.privateMessagesDao().insertMessages(RetrofitInstance.api.getPrivateMessages(userId,"Bearer ${token.value}"))
            }
            catch(e:HttpException){
                if(e.code()==401){
                    errorLogoutHandling()
                    error=true
                }
            }
            catch(e:Exception){
                e.printStackTrace()
            }
        }
    }

    fun sendPImage(uri: Uri, replyId: Int?) {
        viewModelScope.launch {
            try {
                val contentResolver = application.contentResolver

                val cursor = contentResolver.query(uri, null, null, null, null)
                val nameIndex = cursor?.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                cursor?.moveToFirst()
                val fileName = nameIndex?.let { cursor.getString(it) } ?: "temp_file"
                cursor?.close()

                val inputStream = contentResolver.openInputStream(uri)
                val file = File(application.cacheDir, fileName)
                val outputStream = FileOutputStream(file)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                val mime = contentResolver.getType(uri)
                val requestFile = file.readBytes().toRequestBody(mime?.toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("file", file.name, requestFile)

                val link = RetrofitInstance.api.uploadFile("image", body, "Bearer ${token.value}").file_url

                webSocketManaging.sendPMessage(
                    PMessageRequest(
                        receiver_id = currentChatId.value,
                        message_type = "image",
                        file_url = link,
                        reply_message_id = replyId
                    )
                )
            }
            catch (e: HttpException) {
                if (e.code() == 401) {
                    errorLogoutHandling()
                    error = true
                }
            }
            catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun sendPText(text:String,replyId:Int?){
        webSocketManaging.sendPMessage(
            PMessageRequest(
                receiver_id=currentChatId.value,
                message_type="text",
                content=text,
                reply_message_id=replyId
            )
        )
    }

    fun sendPDocument(uri:Uri,replyId:Int?){
        viewModelScope.launch{
            try{
                val inputStream=application.contentResolver.openInputStream(uri)
                val bytes=inputStream?.readBytes()
                inputStream?.close()

                if(bytes!=null){
                    val mime=application.contentResolver.getType(uri) ?: "application/octet-stream"
                    val requestBody=bytes.toRequestBody(mime.toMediaTypeOrNull())
                    val filePart=MultipartBody.Part.createFormData(
                        "file",
                        "document",
                        requestBody
                    )

                    val link=RetrofitInstance.api.uploadFile("document",filePart,"Bearer ${token.value}").file_url

                    webSocketManaging.sendPMessage(
                        PMessageRequest(
                            receiver_id=currentChatId.value,
                            message_type="document",
                            file_url=link,
                            reply_message_id=replyId
                        )
                    )
                }
            }
            catch(e:HttpException){
                if(e.code()==401){
                    errorLogoutHandling()
                    error=true
                }
            }
            catch(e:Exception){
                e.printStackTrace()
            }
        }
    }

    //CHANNEL MESSAGES



    fun updateCurrentChannel(id:Int){
        currentChannelId.value=id
    }

    val UIChannelMessages: StateFlow<List<CMessageWithReply>> = currentChannelId.flatMapLatest { channelId -> db.channelMessagesDao().getMessages(channelId) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun syncChannelMessages(channelId:Int){
        viewModelScope.launch{
            try{
                db.channelMessagesDao().clear()
                db.channelMessagesDao().insertMessages(RetrofitInstance.api.getChannelMessages(channelId,"Bearer ${token.value}"))
            }
            catch(e:HttpException){
                if(e.code()==401){
                    errorLogoutHandling()
                    error=true
                }
            }
            catch(e:Exception){
                e.printStackTrace()
            }
        }
    }

    fun sendCText(text:String,replyId:Int?){
        webSocketManaging.sendCMessage(
            CMessageRequest(
                channel_id=currentChannelId.value,
                message_type="text",
                content=text,
                reply_message_id=replyId
            )
        )
    }

    fun sendCImage(uri:Uri,replyId:Int?){
        viewModelScope.launch{
            try{
                val contentResolver=application.contentResolver

                val cursor=contentResolver.query(uri,null,null,null,null)
                val nameIndex=cursor?.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                cursor?.moveToFirst()
                val fileName=nameIndex?.let{cursor.getString(it)} ?: "temp_file"
                cursor?.close()

                val inputStream=contentResolver.openInputStream(uri)
                val file=File(application.cacheDir,fileName)
                val outputStream=FileOutputStream(file)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                val mime=contentResolver.getType(uri)
                val requestFile=file.readBytes().toRequestBody(mime?.toMediaTypeOrNull())
                val body=MultipartBody.Part.createFormData("file",file.name,requestFile)

                val link=RetrofitInstance.api.uploadFile("image",body,"Bearer ${token.value}").file_url

                webSocketManaging.sendCMessage(
                    CMessageRequest(
                        channel_id=currentChannelId.value,
                        message_type="image",
                        file_url=link,
                        reply_message_id=replyId
                    )
                )
            }
            catch(e:HttpException){
                if(e.code()==401){
                    errorLogoutHandling()
                    error=true
                }
            }
            catch(e:Exception){
                e.printStackTrace()
            }
        }
    }

    fun sendCDocument(uri:Uri,replyId:Int?){
        viewModelScope.launch{
            try{
                val inputStream=application.contentResolver.openInputStream(uri)
                val bytes=inputStream?.readBytes()
                inputStream?.close()

                if(bytes!=null){
                    val mime=application.contentResolver.getType(uri) ?: "application/octet-stream"
                    val requestBody=bytes.toRequestBody(mime.toMediaTypeOrNull())
                    val filePart=MultipartBody.Part.createFormData(
                        "file",
                        "document",
                        requestBody
                    )

                    val link=RetrofitInstance.api.uploadFile("document",filePart,"Bearer ${token.value}").file_url

                    webSocketManaging.sendCMessage(
                        CMessageRequest(
                            channel_id=currentChannelId.value,
                            message_type="document",
                            file_url=link,
                            reply_message_id=replyId
                        )
                    )
                }
            }
            catch(e:HttpException){
                if(e.code()==401){
                    errorLogoutHandling()
                    error=true
                }
            }
            catch(e:Exception){
                e.printStackTrace()
            }
        }
    }

    //VIDEO CALL STUFFS:

    var inCall by mutableStateOf(false)

    var remoteJoined by mutableStateOf(false)

    var micMuted by mutableStateOf(false)

    var videoEnabled by mutableStateOf(true)

    var rtcToken by mutableStateOf("")

    var rtcAppId by mutableStateOf("")

    fun getRTCToken(channelName: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getRTCToken(
                    TokenRequest(
                        channel_name = channelName,
                        uid = id.value
                    )
                )

                rtcToken = response.token
                rtcAppId = response.app_id
            }
            catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun initializeAgora(context: Context) {
        if (AgoraStuff.rtcEngine != null) return

        val config = RtcEngineConfig().apply {
            mContext = context
            mAppId = rtcAppId
            mEventHandler = object : IRtcEngineEventHandler() {

                override fun onUserJoined(uid: Int, elapsed: Int) {
                    AgoraStuff.remoteUid = uid
                    remoteJoined = true
                }

                override fun onUserOffline(uid: Int, reason: Int) {
                    AgoraStuff.remoteUid = -1
                    remoteJoined = false
                }
            }
        }

        AgoraStuff.rtcEngine = RtcEngine.create(config)
        AgoraStuff.rtcEngine?.enableVideo()
    }

    fun joinChannel(channel: String) {

        AgoraStuff.rtcEngine?.startPreview()

        AgoraStuff.rtcEngine?.joinChannel(
            rtcToken,
            channel,
            id.value,
            ChannelMediaOptions().apply {
                clientRoleType = Constants.CLIENT_ROLE_BROADCASTER
                channelProfile = Constants.CHANNEL_PROFILE_COMMUNICATION
                publishCameraTrack = true
                publishMicrophoneTrack = true
                autoSubscribeAudio = true
                autoSubscribeVideo = true
            }
        )

        inCall = true
    }

    fun leaveChannel() {
        AgoraStuff.rtcEngine?.leaveChannel()
        AgoraStuff.rtcEngine?.stopPreview()
        remoteJoined = false
        inCall = false
    }

    fun toggleMute() {
        micMuted = !micMuted
        AgoraStuff.rtcEngine?.muteLocalAudioStream(micMuted)
    }

    fun toggleVideo() {
        videoEnabled = !videoEnabled
        AgoraStuff.rtcEngine?.muteLocalVideoStream(!videoEnabled)
    }

    fun switchCamera() {
        AgoraStuff.rtcEngine?.switchCamera()
    }

    fun destroyAgora() {
        AgoraStuff.rtcEngine?.leaveChannel()
        RtcEngine.destroy()
        AgoraStuff.rtcEngine = null

        inCall = false
        remoteJoined = false
        micMuted = false
        videoEnabled = true
    }


}