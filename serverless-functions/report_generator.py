import json

def generate_report(event, context):
    """
    Simulates a Cloud Function trigger.
    In production, 'event' would contain the userId and date range.
    """
    user_id = event.get('userId', 'Unknown')
    print(f"📄 Generating PDF report for User: {user_id}...")

    # Logic to fetch from Mongo and create PDF would go here
    report_url = f"https://storage.pulse.com/reports/{user_id}_may_2026.pdf"

    return {
        "statusCode": 200,
        "body": json.dumps({"message": "Report generated!", "url": report_url})
    }