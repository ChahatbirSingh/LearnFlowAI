package week11.st1862.finalproject.model

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object QuizBank {
    val questionsByTopic: Map<String, List<QuizQuestion>> = mapOf(
        "arrays" to listOf(
            QuizQuestion(
                question = "What is the time complexity of accessing an element in an array by index?",
                options = listOf("O(1)", "O(n)", "O(log n)", "O(n^2)"),
                correctIndex = 0,
                explanation = "Array indexing provides constant time O(1) random access."
            ),
            QuizQuestion(
                question = "How are array elements stored in physical memory?",
                options = listOf("Contiguous memory locations", "Linked non-adjacent blocks", "Hash buckets", "Binary tree nodes"),
                correctIndex = 0,
                explanation = "Arrays store elements in contiguous memory locations."
            ),
            QuizQuestion(
                question = "What happens when you search for an unsorted element in a standard 1D array of size N?",
                options = listOf("Linear search taking O(N)", "Binary search taking O(log N)", "Instant lookup O(1)", "Sorting taking O(N log N)"),
                correctIndex = 0,
                explanation = "Finding an element in an unsorted array requires scanning up to N elements (linear search)."
            ),
            QuizQuestion(
                question = "Which of the following is a key limitation of static arrays?",
                options = listOf("Fixed size allocated at creation time", "Cannot hold primitive types", "Does not support zero indexing", "Slow element access time"),
                correctIndex = 0,
                explanation = "Static arrays have a fixed size that cannot be dynamically resized after creation."
            ),
            QuizQuestion(
                question = "In a 2D array matrix of size M x N, how many total elements are stored?",
                options = listOf("M * N", "M + N", "2^(M+N)", "M^N"),
                correctIndex = 0,
                explanation = "A 2D array with M rows and N columns holds M * N total elements."
            )
        ),
        "linked_lists" to listOf(
            QuizQuestion(
                question = "What does a node in a singly linked list contain?",
                options = listOf("Data and a reference to the next node", "Data and pointers to both previous and next nodes", "Data and an integer index", "Only references to child nodes"),
                correctIndex = 0,
                explanation = "A node in a singly linked list stores data and a pointer/reference to the next node."
            ),
            QuizQuestion(
                question = "What is the time complexity to insert an element at the head of a linked list?",
                options = listOf("O(1)", "O(n)", "O(log n)", "O(n^2)"),
                correctIndex = 0,
                explanation = "Inserting at the head takes constant time O(1) as no shifting is required."
            ),
            QuizQuestion(
                question = "How does a doubly linked list differ from a singly linked list?",
                options = listOf("Nodes store references to both previous and next nodes", "Nodes are stored in contiguous memory", "Nodes cannot be deleted", "It supports random access by index in O(1)"),
                correctIndex = 0,
                explanation = "Doubly linked list nodes hold pointers to both previous and next nodes."
            ),
            QuizQuestion(
                question = "Which algorithm is commonly used to detect a cycle in a linked list?",
                options = listOf("Floyd's Cycle-Finding Algorithm (Tortoise and Hare)", "Binary Search", "Dijkstra's Algorithm", "Kruskal's Algorithm"),
                correctIndex = 0,
                explanation = "Floyd's Tortoise and Hare algorithm uses slow and fast pointers to detect cycles in O(N) time."
            ),
            QuizQuestion(
                question = "Unlike arrays, linked lists do NOT require which of the following?",
                options = listOf("Contiguous block of memory", "Dynamic memory allocation", "Node references", "Pointers"),
                correctIndex = 0,
                explanation = "Linked list nodes are dynamically allocated anywhere in memory and linked via references."
            )
        ),
        "recursion" to listOf(
            QuizQuestion(
                question = "What is the essential condition required in every recursive function to prevent infinite loops?",
                options = listOf("Base case", "Global loop variable", "While loop", "Array parameter"),
                correctIndex = 0,
                explanation = "A base case specifies the stopping condition for recursive calls."
            ),
            QuizQuestion(
                question = "Which system data structure is used to manage recursive function call frames?",
                options = listOf("Call Stack", "Queue", "Heap", "Hash Table"),
                correctIndex = 0,
                explanation = "The execution call stack tracks active function calls, local variables, and return addresses."
            ),
            QuizQuestion(
                question = "What error occurs if a recursive function lacks a base case or recurses too deeply?",
                options = listOf("StackOverflowError", "NullPointerException", "OutOfMemoryError", "IndexOutOfBoundsException"),
                correctIndex = 0,
                explanation = "Exceeding the call stack memory limit results in a StackOverflowError."
            ),
            QuizQuestion(
                question = "What is tail recursion?",
                options = listOf("When the recursive call is the final operation in the function", "When recursion calls two functions at once", "When the base case occurs first", "When a loop is converted to recursion"),
                correctIndex = 0,
                explanation = "Tail recursion means the recursive call is the last statement executed before returning."
            ),
            QuizQuestion(
                question = "What is the time complexity of the standard recursive Fibonacci implementation without memoization?",
                options = listOf("O(2^n)", "O(n)", "O(n^2)", "O(log n)"),
                correctIndex = 0,
                explanation = "Naive recursive Fibonacci computes overlapping subproblems, leading to exponential O(2^n) time."
            )
        ),
        "sorting" to listOf(
            QuizQuestion(
                question = "Which divide-and-conquer sorting algorithm has a worst-case time complexity of O(n log n)?",
                options = listOf("Merge Sort", "Quick Sort", "Bubble Sort", "Insertion Sort"),
                correctIndex = 0,
                explanation = "Merge Sort guarantees O(n log n) time complexity in worst, average, and best cases."
            ),
            QuizQuestion(
                question = "What is the average time complexity of Quick Sort?",
                options = listOf("O(n log n)", "O(n^2)", "O(n)", "O(log n)"),
                correctIndex = 0,
                explanation = "Quick Sort runs in O(n log n) average time when pivots divide partitions reasonably well."
            ),
            QuizQuestion(
                question = "Which simple sorting algorithm builds the final sorted array one item at a time by inserting elements into place?",
                options = listOf("Insertion Sort", "Merge Sort", "Heap Sort", "Radix Sort"),
                correctIndex = 0,
                explanation = "Insertion Sort takes elements one by one and inserts them into their correct position in the sorted sub-array."
            ),
            QuizQuestion(
                question = "What makes a sorting algorithm 'stable'?",
                options = listOf("It maintains the relative order of equal elements", "It uses O(1) auxiliary space", "It runs in sub-linear time", "It uses random pivot selection"),
                correctIndex = 0,
                explanation = "A stable sort preserves the original relative order of duplicate keys."
            ),
            QuizQuestion(
                question = "Which non-comparison-based sorting algorithm sorts integers by grouping keys by individual digits?",
                options = listOf("Radix Sort", "Quick Sort", "Heap Sort", "Selection Sort"),
                correctIndex = 0,
                explanation = "Radix Sort distributes keys into buckets according to their digits/radix."
            )
        )
    )

    fun getQuestionsForTopic(topicId: String): List<QuizQuestion> {
        val key = topicId.lowercase().replace(" ", "_")
        return questionsByTopic[key] ?: questionsByTopic["arrays"] ?: emptyList()
    }
}
