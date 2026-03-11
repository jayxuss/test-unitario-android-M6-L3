package com.app.testandroid.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UserRepository(
    private val apiService: ApiService,
    private val userDao: UserDao
) {
    fun getUsers(): LiveData<List<User>?> {
        val liveData = MutableLiveData<List<User>?>()
        val call = apiService.getUsers()
        call.enqueue(object : Callback<List<User>> {
            override fun onResponse(
                call: Call<List<User>>,
                response: Response<List<User>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val users = response.body()!!
                    userDao.insertUsers(users)
                    liveData.value = users
                } else {
                    liveData.value = null
                }
            }
            override fun onFailure(call: Call<List<User>>, t: Throwable) {
                liveData.value = null
            }
        })
        return liveData
    }
}
