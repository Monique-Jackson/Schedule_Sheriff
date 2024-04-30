package com.example.schedule_sheriff.ui.Calendar

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.schedule_sheriff.FirebaseHelper
import com.example.schedule_sheriff.Task

class CalendarViewModel : ViewModel() {

    private lateinit var firebaseHelper: FirebaseHelper
    private val _tasks = MutableLiveData<List<Task>>()
    val tasks: LiveData<List<Task>> = _tasks

    // LiveData for categories
    val categories: MutableLiveData<List<String>> by lazy {
        MutableLiveData<List<String>>()
    }

    // Initialize ViewModel with FirebaseHelper
    fun init(firebaseHelper: FirebaseHelper) {
        this.firebaseHelper = firebaseHelper
    }

    // Fetch categories from Firebase
    fun fetchCategories() {
        firebaseHelper.getCategories { categoriesList ->
            categories.postValue(categoriesList)
        }
    }

    fun fetchTasks() {
        firebaseHelper.getTasks { tasks ->
            _tasks.postValue(tasks)
        }
    }
}
