package desafio

import java.util.Date
import kotlin.random.Random

data class Task(
    val id: Int,
    val title: String,
    val description: String?,
    val isCompleted: Boolean,
    val createdAt: Date
)

sealed class Result {
    data class Success(val data: String): Result()
    data class Failure(val exception: Exception): Result()
}

interface TaskList<T> {
    fun add(item: T)
    fun list(): List<T>
    fun searchById(id: Int?): T?
    fun updateStatus(id: Int?): T?
    fun deleteByID(id: Int?)
    fun filterByStatus(taskStatus: Boolean?): List<Task>?
    fun countTasks(): Int
}

class TaskManager: TaskList<Task> {
    private val taskList = mutableListOf<Task>()

    companion object {
        fun getTaskId() : Int {
            return Random.nextInt(0, 101)
        }
    }

    override fun add(item: Task) {
        taskList.add(item)
    }

    override fun list(): List<Task> {
        return taskList.toList()
    }

    override fun searchById(id: Int?): Task? {
        return taskList.find { it.id == id }
    }

    override fun updateStatus(id: Int?): Task? {
        val taskToUpdate = taskList.find { it.id == id }

        if (taskToUpdate != null) {
            if (taskList.removeIf { it.id == id }) {
                val updatedTask = taskToUpdate.copy(isCompleted = !taskToUpdate.isCompleted)
                taskList.add(updatedTask)

                return updatedTask
            }
        }

        return taskToUpdate
    }

    override fun deleteByID(id: Int?) {
        taskList.removeIf { it.id == id }
    }

    override fun filterByStatus(taskStatus: Boolean?): List<Task>? {
        val filteredList = taskList.filter { it.isCompleted == taskStatus }

        return if (filteredList.isNotEmpty()) {
            filteredList.toList()
        } else {
            null
        }
    }

    override fun countTasks(): Int {
        return taskList.count()
    }
}

fun handleResult(result: Result) {
    println(
        when (result) {
            is Result.Success -> "Success(message=${result.data})"
            is Result.Failure -> "Failure(message=${result.exception.message})"
        }
    )
}

fun addTask(): Task {
    val id = TaskManager.getTaskId()

    var taskTitle: String? = null
    println("Add the task title: ")

    while(taskTitle == null) {
        println("->")

        taskTitle = readlnOrNull()
        if (taskTitle.isNullOrEmpty()) {
            println("The task title is invalid. Try again.")
        }
    }

    var taskDescription: String? = null
    println("Add the task description: ")

    while(taskDescription == null) {
        println("->")

        taskDescription = readlnOrNull()
        if (taskDescription.isNullOrEmpty()) {
            taskDescription = "empty"
        }
    }

    return Task(
        id = id,
        title = taskTitle,
        description = taskDescription,
        isCompleted = false,
        createdAt = Date()
    )
}

fun showMenu() {
    println(
        """
            +--------------------------------+
            | TASK MANAGER - TASKS           |
            +--------------------------------+
            | 1 - Add                        |
            | 2 - List all                   |
            | 3 - Search by id               |
            | 4 - Delete by id               |
            | 5 - Update status              |
            | 6 - Filter tasks by status     |
            | 7 - Tasks count                |
            | 8 - Close                      |
            +--------------------------------+
        """
    )

    println("\n Type the desired action: ")
    println("->")
}

fun main() {
    val taskList = TaskManager()
    var action: Int? = null

    while (action != 8) {
        showMenu()
        action = readlnOrNull()?.toIntOrNull()

        when (action) {
            1 -> {
                val task = addTask()
                taskList.add(item = task)

                println("The task with id: ${task.id} was added successfully!")
            }
            2 -> {
                val taskList = taskList.list()

                if (taskList.isEmpty()) println("The task list is empty!")
                println("Tasks")

                taskList.forEach { (id, title, _, isCompleted) ->
                    println("$id: ($title, $isCompleted)")
                }
            }
            3 -> {
                var id: Int? = null
                println("Type the task id to be searched: ")

                while (id == null) {
                    println("->")

                    id = readlnOrNull()?.toIntOrNull()
                    if (id == null) {
                        println("The inserted id is invalid. Try again.")
                    }

                    val searchedTask = taskList.searchById(id = id)
                    if (searchedTask != null) {
                        println("The searched task is ${searchedTask.title} with id ${searchedTask.id} and status ${searchedTask.isCompleted}")
                    } else {
                        println("The task with id $id does not exist.")
                    }
                }
            }
            4 -> {
                var id: Int? = null
                println("Type the task id to be deleted: ")

                while (id == null) {
                    println("->")

                    id = readlnOrNull()?.toIntOrNull()
                    if (id == null) {
                        println("The inserted id is invalid. Try again.")
                    }

                    taskList.deleteByID(id = id)
                    println("Task deleted sucessfully!")
                }
            }
            5 -> {
                var id: Int? = null
                println("Type the task id to be updated: ")

                while (id == null) {
                    println("->")

                    id = readlnOrNull()?.toIntOrNull()
                    if (id == null) {
                        println("The inserted id is invalid. Try again.")
                    }

                    val updatedTask = taskList.updateStatus(id)
                    if (updatedTask != null) {
                        println("Task with id ${updatedTask.id} updated successfully to ${updatedTask.isCompleted}!")
                    } else {
                        println("The task with id $id does not exist.")
                    }
                }
            }
            6 -> {
                var status: Boolean? = null
                println("Which status do you want to filter?")

                while (status == null) {
                    println("->")

                    status = readlnOrNull()?.toBooleanStrictOrNull()
                    if (status == null) {
                        println("The status is invalid. Try again.")
                    }

                    val filteredList = taskList.filterByStatus(status)
                    if (filteredList != null) {
                        if (status == true) {
                            println("Completed tasks:")
                            for (task in filteredList) {
                                println("ID: ${task.id} | Title ${task.title} | Completed: ${task.isCompleted} | Created at: ${task.createdAt}")
                            }
                        } else {
                            println("Uncompleted tasks:")
                            for (task in filteredList) {
                                println("ID: ${task.id} | Title ${task.title} | Completed: ${task.isCompleted} | Created at: ${task.createdAt}")
                            }
                        }
                    }
                }
            }
            7 -> {
                val taskCount = taskList.countTasks()
                println("The total task count is $taskCount")
            }
            8 -> {
                println("Thank you for use our system!")
            }
            else -> {
                println("Unknown action, please try again.")
            }
        }
    }
}