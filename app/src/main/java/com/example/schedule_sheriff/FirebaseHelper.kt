package com.example.schedule_sheriff

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

object FirebaseHelper {
    val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    val databaseReference: DatabaseReference =
        FirebaseDatabase.getInstance("https://opsc7311poe-aabc2-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("users")

    private var currentUser: String? = null // Store current user ID

    // Method to set current user
    fun setCurrentUser(userId: String?) {
        currentUser = userId
    }

    // Method to get current user
    fun getCurrentUser(): String? {
        return currentUser
    }

    // Extension function to add a listener for a single value event
    inline fun DatabaseReference.addSingleValueEventListener(crossinline onDataChange: (DataSnapshot) -> Unit, crossinline onCancelled: (DatabaseError) -> Unit) {
        addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                onDataChange(snapshot)
            }

            override fun onCancelled(error: DatabaseError) {
                onCancelled(error)
            }
        })
    }

    // Function to fetch categories from Firebase
    fun getCategories(callback: (List<String>) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val categoriesRef = databaseReference.child(userId).child("categories")
            categoriesRef.addSingleValueEventListener({ snapshot ->
                val categories = mutableListOf<String>()
                for (categorySnapshot in snapshot.children) {
                    val categoryName = categorySnapshot.key // Use category name as the name
                    categoryName?.let { categories.add(it) }
                }
                callback(categories)
            }, {
                // Handle database error
                callback(emptyList())
            })
        } else {
            // Handle case where user is not logged in
            callback(emptyList())
        }
    }

    // Function to fetch all tasks from Firebase under all categories
    fun getTasks(callback: (List<Task>) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            userRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(userSnapshot: DataSnapshot) {
                    val tasks = mutableListOf<Task>()
                    val categoriesSnapshot = userSnapshot.child("categories")
                    for (categorySnapshot in categoriesSnapshot.children) {
                        val tasksSnapshot = categorySnapshot.child("tasks")
                        for (taskSnapshot in tasksSnapshot.children) {
                            val task = taskSnapshot.getValue(Task::class.java)
                            task?.let { tasks.add(it) }
                        }
                    }
                    callback(tasks)
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle database error
                    callback(emptyList())
                }
            })
        } else {
            // Handle case where user is not logged in
            callback(emptyList())
        }
    }

    // Function to fetch categories and their data from Firebase
    fun getCategoriesWithData(callback: (List<CategoryData>) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val categoriesRef = databaseReference.child(userId).child("categories")
            categoriesRef.addSingleValueEventListener({ snapshot ->
                val categoryDataList = mutableListOf<CategoryData>()
                for (categorySnapshot in snapshot.children) {
                    val categoryName = categorySnapshot.child("name").getValue(String::class.java)
                    val categoryColor = categorySnapshot.child("color").getValue(String::class.java)
                    val tasksSnapshot = categorySnapshot.child("tasks")
                    val tasksList = mutableListOf<Task>()
                    for (taskSnapshot in tasksSnapshot.children) {
                        val task = taskSnapshot.getValue(Task::class.java)
                        task?.let { tasksList.add(it) }
                    }
                    // Create CategoryData object with category name and tasks
                    categoryName?.let {
                        val categoryData = CategoryData(it, categoryColor ?: "", tasksList)
                        categoryDataList.add(categoryData)
                    }
                }
                callback(categoryDataList)
            }, {
                // Handle database error
                callback(emptyList())
            })
        } else {
            // Handle case where user is not logged in
            callback(emptyList())
        }
    }

    fun getTasksForCategory(category: String, callback: (List<Task>) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val categoryRef = databaseReference.child(userId).child("categories").child(category).child("tasks")
            categoryRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(tasksSnapshot: DataSnapshot) {
                    val tasks = mutableListOf<Task>()
                    for (taskSnapshot in tasksSnapshot.children) {
                        val task = taskSnapshot.getValue(Task::class.java)
                        task?.let { tasks.add(it) }
                    }
                    callback(tasks)
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle database error
                    callback(emptyList())
                }
            })
        } else {
            // Handle case where user is not logged in
            callback(emptyList())
        }
    }
}


