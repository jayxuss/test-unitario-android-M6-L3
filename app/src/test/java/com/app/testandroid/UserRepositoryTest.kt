package com.app.testandroid

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.app.testandroid.data.ApiService
import com.app.testandroid.data.User
import com.app.testandroid.data.UserDao
import com.app.testandroid.data.UserRepository
import okhttp3.mockwebserver.MockResponse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito
import retrofit2.Retrofit
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import retrofit2.converter.gson.GsonConverterFactory

class UserRepositoryTest {
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()
    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService
    private lateinit var mockUserDao: UserDao
    private lateinit var repository: UserRepository

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        mockUserDao = Mockito.mock(UserDao::class.java)
        repository = UserRepository(apiService, mockUserDao)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun getUsers_SuccessfulResponse_DataStoredLocally() {
        val jsonResponse = """
            [
                {"id":1, "name":"Juan"},
                {"id":2, "name":"Maria"},
                {"id":3, "name":"Pedro"}
            ]
        """
        mockWebServer.enqueue(
            MockResponse().setResponseCode(200).setBody(jsonResponse)
        )
        val liveData = repository.getUsers()
        val latch = CountDownLatch(1)
        var result: List<User>? = null
        val observer = Observer<List<User>?> {
            result = it
            latch.countDown()
        }
        liveData.observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)
        assertNotNull(result)
        Mockito.verify(mockUserDao).insertUsers(Mockito.anyList())
    }

    @Test
    fun getUsers_ApiError_NoDataStoredLocally() {
        mockWebServer.enqueue(
            MockResponse().setResponseCode(500)
        )
        val liveData = repository.getUsers()
        val latch = CountDownLatch(1)
        var result: List<User>? = null
        val observer = Observer<List<User>?> {
            result = it
            latch.countDown()
        }
        liveData.observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)
        assertNull(result)
        Mockito.verify(mockUserDao, Mockito.never())
            .insertUsers(Mockito.anyList())
    }
}
