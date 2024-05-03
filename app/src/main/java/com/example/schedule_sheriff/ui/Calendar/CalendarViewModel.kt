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

    private val _categories = MutableLiveData<List<String>>()
    val categories: LiveData<List<String>> = _categories

    // Initialize ViewModel with FirebaseHelper
    fun init(firebaseHelper: FirebaseHelper) {
        this.firebaseHelper = firebaseHelper
    }

    // Fetch categories from Firebase
    fun fetchCategoriesAndTasks() {
        firebaseHelper.getCategories { categoriesList ->
            _categories.postValue(categoriesList)
            // Fetch tasks after categories are fetched
            fetchTasks()
        }
    }

    private fun fetchTasks() {
        firebaseHelper.getTasks { tasks ->
            _tasks.postValue(tasks)
        }
    }
}
