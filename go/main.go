package main

import (
	"fmt"
	"log"
	"math/rand"
	"os"
	"strings"
	"sync"
	"time"
)

// Task represents a single unit of work to be processed by a worker goroutine.
type Task struct {
	ID   int
	Name string
	Data string
}

// Result represents the output of a processed task.
type Result struct {
	WorkerID      int
	TaskName      string
	ProcessedData string
	ProcessTime   time.Duration
}

// SharedResults provides thread-safe storage for processed results using a mutex.
type SharedResults struct {
	mu      sync.Mutex
	results []Result
}

// AddResult safely appends a result to the shared results slice.
func (sr *SharedResults) AddResult(result Result) {
	sr.mu.Lock()
	defer sr.mu.Unlock()
	sr.results = append(sr.results, result)
	log.Printf("Result stored: Worker-%d processed '%s'\n", result.WorkerID, result.TaskName)
}

// GetResults returns a copy of all stored results.
func (sr *SharedResults) GetResults() []Result {
	sr.mu.Lock()
	defer sr.mu.Unlock()
	copied := make([]Result, len(sr.results))
	copy(copied, sr.results)
	return copied
}

// WriteToFile writes all results to the specified output file.
// Uses defer to ensure the file is properly closed regardless of errors.
func (sr *SharedResults) WriteToFile(filename string) error {
	file, err := os.Create(filename)
	if err != nil {
		log.Printf("ERROR: Failed to create output file '%s': %v\n", filename, err)
		return fmt.Errorf("failed to create file: %w", err)
	}
	defer file.Close()

	sr.mu.Lock()
	defer sr.mu.Unlock()

	_, err = fmt.Fprintln(file, "========================================")
	if err != nil {
		return fmt.Errorf("write error: %w", err)
	}
	fmt.Fprintln(file, "   DATA PROCESSING SYSTEM - RESULTS")
	fmt.Fprintln(file, "========================================")
	fmt.Fprintln(file)

	for i, result := range sr.results {
		_, err = fmt.Fprintf(file, "%d. Worker-%d processed '%s' | Data: %s | Time: %v\n",
			i+1, result.WorkerID, result.TaskName, result.ProcessedData, result.ProcessTime)
		if err != nil {
			log.Printf("ERROR: Failed to write result %d: %v\n", i+1, err)
			return fmt.Errorf("write error at result %d: %w", i+1, err)
		}
	}

	fmt.Fprintln(file)
	fmt.Fprintln(file, "========================================")
	fmt.Fprintf(file, "Total results processed: %d\n", len(sr.results))
	fmt.Fprintln(file, "========================================")

	log.Printf("Results successfully written to file: %s\n", filename)
	return nil
}

// worker is a goroutine that reads tasks from a channel, processes them,
// and stores results in the shared results resource.
func worker(id int, taskChan <-chan Task, sharedResults *SharedResults, wg *sync.WaitGroup) {
	defer wg.Done()

	log.Printf("Worker-%d STARTED - Ready to process tasks.\n", id)
	fmt.Printf("[Worker-%d] STARTED - Ready to process tasks.\n", id)

	tasksProcessed := 0

	for task := range taskChan {
		fmt.Printf("[Worker-%d] Processing: %s ...\n", id, task.Name)
		log.Printf("Worker-%d processing task: %s\n", id, task.Name)

		// Simulate computational work with a random delay (500ms - 2000ms)
		processingTime := time.Duration(rand.Intn(1500)+500) * time.Millisecond
		time.Sleep(processingTime)

		// Generate processed data
		processedData := strings.ToUpper(task.Data)

		// Create and store result
		result := Result{
			WorkerID:      id,
			TaskName:      task.Name,
			ProcessedData: processedData,
			ProcessTime:   processingTime,
		}
		sharedResults.AddResult(result)

		fmt.Printf("[Worker-%d] Completed: %s (%v)\n", id, task.Name, processingTime)
		tasksProcessed++
	}

	log.Printf("Worker-%d COMPLETED - Processed %d tasks total.\n", id, tasksProcessed)
	fmt.Printf("[Worker-%d] COMPLETED - Processed %d tasks total.\n", id, tasksProcessed)
}

// generateTaskData creates simulated data for a given task index.
func generateTaskData(index int) string {
	dataTypes := []string{
		"sensor_reading_alpha", "network_packet_beta", "log_entry_gamma",
		"transaction_delta", "telemetry_epsilon", "metric_zeta",
		"signal_eta", "payload_theta", "record_iota", "stream_kappa",
		"event_lambda", "batch_mu",
	}
	return fmt.Sprintf("%s_%d", dataTypes[(index-1)%len(dataTypes)], index)
}

func main() {
	const numWorkers = 4
	const numTasks = 12

	// Set up logging to file
	logFile, err := os.Create("data_processing.log")
	if err != nil {
		fmt.Fprintf(os.Stderr, "Failed to create log file: %v\n", err)
		os.Exit(1)
	}
	defer logFile.Close()
	log.SetOutput(logFile)
	log.SetFlags(log.Ldate | log.Ltime | log.Lmicroseconds)

	fmt.Println("========================================")
	fmt.Println("   DATA PROCESSING SYSTEM - GO")
	fmt.Println("========================================")
	fmt.Printf("Workers: %d | Tasks: %d\n", numWorkers, numTasks)
	fmt.Println("========================================")
	fmt.Println()

	log.Println("Data Processing System starting...")

	// Create shared resources
	// In Go, channels serve as a concurrency-safe queue for task assignments
	taskChan := make(chan Task, numTasks)
	sharedResults := &SharedResults{}
	var wg sync.WaitGroup

	// Populate the task channel (shared queue)
	fmt.Println("--- Loading Tasks Into Queue ---")
	for i := 1; i <= numTasks; i++ {
		task := Task{
			ID:   i,
			Name: fmt.Sprintf("Task-%d", i),
			Data: generateTaskData(i),
		}
		taskChan <- task
		fmt.Printf("  Added: %s\n", task.Name)
		log.Printf("Task added to queue: %s\n", task.Name)
	}
	close(taskChan) // Signal that no more tasks will be sent
	fmt.Printf("--- All %d Tasks Loaded ---\n\n", numTasks)

	// Launch worker goroutines
	fmt.Println("--- Launching Worker Goroutines ---")
	fmt.Println()
	for i := 1; i <= numWorkers; i++ {
		wg.Add(1)
		go worker(i, taskChan, sharedResults, &wg)
	}

	// Wait for all workers to complete
	wg.Wait()

	// Display and save results
	fmt.Println()
	fmt.Println("========================================")
	fmt.Println("   PROCESSING COMPLETE")
	fmt.Println("========================================")

	results := sharedResults.GetResults()
	fmt.Printf("Total results: %d/%d\n", len(results), numTasks)
	fmt.Println()
	fmt.Println("--- Results ---")
	for _, result := range results {
		fmt.Printf("  > Worker-%d processed '%s' | Data: %s | Time: %v\n",
			result.WorkerID, result.TaskName, result.ProcessedData, result.ProcessTime)
	}

	// Write results to file with error checking
	if err := sharedResults.WriteToFile("results_output.txt"); err != nil {
		fmt.Fprintf(os.Stderr, "ERROR: Failed to save results: %v\n", err)
		log.Printf("ERROR: Failed to save results: %v\n", err)
	} else {
		fmt.Println("\nResults saved to: results_output.txt")
	}

	fmt.Println("Log saved to: data_processing.log")
	fmt.Println("========================================")

	log.Println("Data Processing System finished successfully.")
}
