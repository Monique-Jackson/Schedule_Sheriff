package com.example.schedule_sheriff

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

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

    // Function to get task details by task name
    fun getTaskByName(taskName: String, callback: (Task?) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            userRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(userSnapshot: DataSnapshot) {
                    var foundTask: Task? = null
                    val categoriesSnapshot = userSnapshot.child("categories")
                    for (categorySnapshot in categoriesSnapshot.children) {
                        val tasksSnapshot = categorySnapshot.child("tasks")
                        for (taskSnapshot in tasksSnapshot.children) {
                            val task = taskSnapshot.getValue(Task::class.java)
                            if (task != null && task.task_name == taskName) {
                                foundTask = task
                                break
                            }
                        }
                        if (foundTask != null) {
                            break
                        }
                    }
                    callback(foundTask)
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle database error
                    callback(null)
                }
            })
        } else {
            // Handle case where user is not logged in
            callback(null)
        }
    }

    // Define a method to save a task to Firebase Realtime Database
    fun saveTask(
        category: String,
        taskName: String,
        taskData: Map<String, Any>,
        callback: (Boolean) -> Unit
    ) {
        val userId = getCurrentUser()
        if (userId != null) {
            val categoryRef = databaseReference.child(userId).child("categories").child(category)
            val taskRef = categoryRef.child("tasks").child(taskName)

            taskRef.setValue(taskData)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // Task saved successfully
                        callback(true)
                    } else {
                        // Failed to save task
                        callback(false)
                    }
                }
        }
    }

    // Extension function to add a listener for a single value event
    inline fun DatabaseReference.addSingleValueEventListener(
        crossinline onDataChange: (DataSnapshot) -> Unit,
        crossinline onCancelled: (DatabaseError) -> Unit
    ) {
        addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                onDataChange(snapshot)
            }

            override fun onCancelled(error: DatabaseError) {
                onCancelled(error)
            }
        })
    }

    val userId = getCurrentUser()

    // Methods for total Hours saved and get

    // Function to save totalHrs under a user
    fun saveTotalHours(callback: (Boolean) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId).child("worked_hours")

            // Fetch all the worked_hours for the user
            userRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    var totalHours = 0.0
                    for (dateSnapshot in snapshot.children) {
                        val hours = dateSnapshot.getValue(Double::class.java)
                        if (hours != null) {
                            totalHours += hours
                        }
                    }

                    // Save the calculated total hours
                    val totalHoursRef = databaseReference.child(userId).child("totalHours")
                    totalHoursRef.setValue(totalHours)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                callback(true)
                            } else {
                                // Handle failure to save total hours
                                callback(false)
                            }
                        }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle database error
                    callback(false)
                }
            })
        } else {
            // Handle case where user is not logged in
            callback(false)
        }
    }


    // Function to get totalHrs for a user
    fun getTotalHours(callback: (Double?) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            userRef.child("totalHours")
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val totalHours = snapshot.getValue(Double::class.java)
                        callback(totalHours)
                    }

                    override fun onCancelled(error: DatabaseError) {
                        // Handle database error
                        callback(null)
                    }
                })
        } else {
            // Handle case where user is not logged in
            callback(null)
        }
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

    // Function to save worked hours with the current date
    fun saveWorkedHoursWithDate(hrs: Double, callback: (Boolean) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId).child("worked_hours")
            val currentDate = getCurrentDateString()
            val workedHoursRef = userRef.child(currentDate)

            workedHoursRef.setValue(hrs)
                .addOnSuccessListener { callback(true) }
                .addOnFailureListener { callback(false) }
        } else {
            callback(false)
        }
    }


    // Helper function to get the current date string in the desired format
    private fun getCurrentDateString(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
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

    // Function to upload image to Firebase Storage
    fun uploadImage(imageUri: Uri?, callback: (String?) -> Unit) {
        if (imageUri == null) {
            callback(null)
            return
        }

        val userId = getCurrentUser()
        if (userId != null) {
            val storageRef: StorageReference = FirebaseStorage.getInstance().reference
            val imagesRef = storageRef.child("images")
            val imageFileName =
                UUID.randomUUID().toString() // Generate a unique file name for the image

            val imageRef = imagesRef.child("$userId/$imageFileName")

            val uploadTask = imageRef.putFile(imageUri)
            uploadTask.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // After successful download URL retrieval
                    imageRef.downloadUrl.addOnSuccessListener { uri ->
                        val imageUrl = uri.toString()
                        // Call the callback function with the URL
                        callback(imageUrl)
                    }.addOnFailureListener {
                        // Handle failure to get download URL
                        callback(null)
                    }
                } else {
                    // Handle failure to upload image
                    callback(null)
                }
            }
        } else {
            // Handle case where user is not logged in
            callback(null)
        }
    }



    fun getCategoriesWithData(callback: (List<CategoryData>) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val categoriesRef = databaseReference.child(userId).child("categories")
            categoriesRef.addSingleValueEventListener({ snapshot ->
                val categoryDataList = mutableListOf<CategoryData>()
                for (categorySnapshot in snapshot.children) {
                    val categoryName = categorySnapshot.child("name").getValue(String::class.java)
                    val categoryColor =
                        categorySnapshot.child("color").getValue(String::class.java)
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
            val categoryRef =
                databaseReference.child(userId).child("categories").child(category).child("tasks")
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

    // Function to get profile data by profile name
    fun getProfileData(profileName: String, callback: (minGoal: Int?, maxGoal: Int?) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId).child("profileData").child(profileName)
            userRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(dataSnapshot: DataSnapshot) {
                    val minGoal = dataSnapshot.child("min_goal").getValue(Int::class.java)
                    val maxGoal = dataSnapshot.child("max_goal").getValue(Int::class.java)
                    callback(minGoal, maxGoal)
                }

                override fun onCancelled(databaseError: DatabaseError) {
                    // Handle error
                    callback(null, null)
                }
            })
        } else {
            // Handle case where user is not logged in
            callback(null, null)
        }
    }


    // Function to save total, minimum, and maximum hours to Firebase
    fun saveHourData(
        totalHours: Double,
        minHours: Double,
        maxHours: Double,
        callback: (Boolean) -> Unit
    ) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            val hourDataMap = mapOf(
                "totalHours" to totalHours,
                "minHours" to minHours,
                "maxHours" to maxHours
            )
            userRef.updateChildren(hourDataMap)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true)
                    } else {
                        // Handle failure to save hour data
                        callback(false)
                    }
                }
        } else {
            // Handle case where user is not logged in
            callback(false)
        }
    }

    fun getAllWorkedHours(userId: String, callback: (Map<String, String>) -> Unit) {
        val userReference = databaseReference.child(userId).child("worked_hours")
        userReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val workedHoursMap = mutableMapOf<String, String>()
                for (dateSnapshot in snapshot.children) {
                    val date = dateSnapshot.key ?: continue
                    val hoursWorked = dateSnapshot.getValue(Double::class.java) ?: 0.0
                    val hours = hoursWorked.toInt()
                    val minutes = ((hoursWorked - hours) * 60).toInt()
                    val seconds = (((hoursWorked - hours) * 60 - minutes) * 60).toInt()
                    val formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                    workedHoursMap[date] = formattedTime
                }
                callback.invoke(workedHoursMap)
            }

            override fun onCancelled(error: DatabaseError) {
                callback.invoke(emptyMap())
            }
        })
    }


    // Function to get minimum hours from Firebase
    fun getMinHours(callback: (String) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            userRef.child("minHours").addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val minHours = snapshot.getValue(Double::class.java)
                    if (minHours != null) {
                        val hours = minHours.toInt()
                        val minutes = ((minHours - hours) * 60).toInt()
                        val seconds = (((minHours - hours) * 60 - minutes) * 60).toInt()
                        val formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                        callback(formattedTime)
                    } else {
                        callback("00:00:00")
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle database error
                    callback("00:00:00")
                }
            })
        } else {
            // Handle case where user is not logged in
            callback("00:00:00")
        }
    }


    // Function to get maximum hours from Firebase
    fun getMaxHours(callback: (String) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            userRef.child("maxHours").addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val maxHours = snapshot.getValue(Double::class.java)
                    if (maxHours != null) {
                        val hours = maxHours.toInt()
                        val minutes = ((maxHours - hours) * 60).toInt()
                        val seconds = (((maxHours - hours) * 60 - minutes) * 60).toInt()
                        val formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                        callback(formattedTime)
                    } else {
                        callback("05:00:00")
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle database error
                    callback("05:00:00")
                }
            })
        } else {
            // Handle case where user is not logged in
            callback("05:00:00")
        }
    }

    // Function to get totalHrs for a user
    fun getTotalHoursString(callback: (String) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            userRef.child("totalHours")
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val totalHours = snapshot.getValue(Double::class.java) ?: 0.0
                        val hours = totalHours.toInt()
                        val minutes = ((totalHours - hours) * 60).toInt()
                        val seconds = (((totalHours - hours) * 60 - minutes) * 60).toInt()
                        val formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                        callback(formattedTime)
                    }

                    override fun onCancelled(error: DatabaseError) {
                        // Handle database error
                        callback("00:00:00")
                    }
                })
        } else {
            // Handle case where user is not logged in
            callback("00:00:00")
        }
    }
    //Gets the number of trophies:
    fun getTotalTrophies(callback: (Int) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val totalTrophiesRef = databaseReference.child(userId.toString()).child("Trophies")
            totalTrophiesRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(dataSnapshot: DataSnapshot) {
                    val totalTrophies = dataSnapshot.getValue(Int::class.java) ?: 0
                    callback(totalTrophies)
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle database error
                    callback(0)
                }
            })
        } else {
            // Handle case where user is not logged in
            callback(0)
        }
    }
    //function to save new number of trophies to the firebase
    fun saveTotalTrophies(trophies: Int, callback: (Boolean) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val totalTrophiesRef = databaseReference.child(userId.toString()).child("Trophies")
            totalTrophiesRef.setValue(trophies)
                .addOnSuccessListener {
                    callback(true) // Callback indicating success
                }
                .addOnFailureListener { exception ->
                    // Handle failure
                    callback(false)
                }
        } else {
            // Handle case where user is not logged in
            callback(false)
        }
    }

    fun getMaxHoursDouble(callback: (Double?) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            userRef.child("maxHours").addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val maxHours = snapshot.getValue(Double::class.java)
                    callback(maxHours)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(null)
                }
            })
        } else {
            callback(null)
        }
    }
    fun getCurrentMinHours(callback: (Double?) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            userRef.child("currentMinHours").addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val currentMinHours = snapshot.getValue(Double::class.java)
                    callback(currentMinHours)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(null)
                }
            })
        } else {
            callback(null)
        }
    }

    // Function to get the current maximum hours from Firebase
    fun getCurrentMaxHours(callback: (Double?) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            userRef.child("currentMaxHours").addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val currentMaxHours = snapshot.getValue(Double::class.java)
                    callback(currentMaxHours)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(null)
                }
            })
        } else {
            callback(null)
        }
    }

    // Function to save the current minimum hours to Firebase
    fun saveCurrentMinHours(minHours: Double?, callback: (Boolean) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            userRef.child("currentMinHours").setValue(minHours)
                .addOnSuccessListener {
                    callback(true) // Callback indicating success
                }
                .addOnFailureListener { exception ->
                    // Handle failure
                    callback(false)
                }
        } else {
            callback(false)
        }
    }

    // Function to save the current maximum hours to Firebase
    fun saveCurrentMaxHours(maxHours: Double?, callback: (Boolean) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            userRef.child("currentMaxHours").setValue(maxHours)
                .addOnSuccessListener {
                    callback(true) // Callback indicating success
                }
                .addOnFailureListener { exception ->
                    // Handle failure
                    callback(false)
                }
        } else {
            callback(false)
        }
    }

    fun getMinHoursDouble(callback: (Double?) -> Unit) {
        val userId = getCurrentUser()
        if (userId != null) {
            val userRef = databaseReference.child(userId)
            userRef.child("minHours").addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val minHours = snapshot.getValue(Double::class.java)
                    callback(minHours)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(null)
                }
            })
        } else {
            callback(null)
        }
    }
}


