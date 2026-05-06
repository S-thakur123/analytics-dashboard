import pika
import json  # Built-in

def callback(ch, method, properties, body):
    try:
        data = json.loads(body)
        value = data.get('value', 0)

        if value > 10000:
            print(f"🚨 WHALE DETECTED: ${value}")
        else:
            print(f"✅ Transaction: ${value}")
    except Exception as e:
        print(f"❌ Error: {e}")

# Connection to RabbitMQ
try:
    # Use 'localhost' if running the script manually from IntelliJ
    connection = pika.BlockingConnection(pika.ConnectionParameters(host='localhost'))
    channel = connection.channel()
    channel.queue_declare(queue='transaction_queue')
    channel.basic_consume(queue='transaction_queue', on_message_callback=callback, auto_ack=True)

    print("🕵️ Alerting Service is watching the Java pipeline...")
    channel.start_consuming()
except Exception as e:
    print(f"🔌 Connection Error: {e}. Is the 'pulse-broker' container running?")