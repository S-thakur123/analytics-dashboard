import pika
import json

def process_and_enrich(transaction):
    # Example: Add a 'processed_at' timestamp and normalize currency
    transaction['processed_at'] = "2026-05-05T21:57:13Z"
    transaction['currency'] = "USD"
    return transaction

def on_message_received(ch, method, properties, body):
    raw_data = json.loads(body)
    enriched_data = process_and_enrich(raw_data)

    # In a real pipeline, you would now save this to a
    # 'Cleaned_Data' collection in MongoDB.
    print(f"📦 Pipeline Processed: {enriched_data['id']}")

connection = pika.BlockingConnection(pika.ConnectionParameters(host='pulse-broker'))
channel = connection.channel()
channel.queue_declare(queue='transaction_queue')
channel.basic_consume(queue='transaction_queue', on_message_callback=on_message_received, auto_ack=True)

print("🚀 Data Pipeline Worker is active and processing streams...")
channel.start_consuming()