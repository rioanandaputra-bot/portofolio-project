package com.availity.pls

import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.functions._

/**
 * PoC: Healthcare Provider Data Processor
 * This script demonstrates a data-intensive service component for processing
 * NPI (National Provider Identifier) data using Apache Spark and Scala.
 */
object ProviderDataProcessor {
  def main(args: Array[String]): Unit = {
    // Initialize Spark Session
    val spark = SparkSession.builder()
      .appName("Availity Provider Data Processor")
      .master("local[*]") // Run locally for PoC
      .getBooleanConf("spark.driver.host", "localhost")
      .getOrCreate()

    import spark.implicits._

    // Mock Data: Raw Provider Updates
    val rawProviderData = Seq(
      ("1234567890", "John Doe", "Internal Medicine", "Active"),
      ("0987654321", "Jane Smith", "Pediatrics", "Inactive"),
      ("1122334455", "Bob Wilson", "Cardiology", "Active")
    ).toDF("npi", "provider_name", "taxonomy", "status")

    // Processing Logic: Filter Active Providers and Normalize
    val processedData = rawProviderData
      .filter(col("status") === "Active")
      .withColumn("processed_at", current_timestamp())
      .withColumn("data_source", lit("PLS_CORE"))

    println("--- Processed Healthcare Provider Data ---")
    processedData.show()

    // Demonstrate Domain-Driven Design approach in code
    println("Normalizing taxonomy codes...")
    val normalizedData = processedData.withColumn("taxonomy_code", 
      when(col("taxonomy") === "Internal Medicine", "207R00000X")
      .when(col("taxonomy") === "Cardiology", "207RC0000X")
      .otherwise("UNKNOWN")
    )
    
    normalizedData.show()

    spark.stop()
  }
}
