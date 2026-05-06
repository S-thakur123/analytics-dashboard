import jsPDF from 'jspdf';
import 'jspdf-autotable';

export const generatePDF = (data, isLive) => {
  const doc = new jsPDF();
  const reportType = isLive ? "Live Stream Snapshot" : "Historical Search Report";
  const timestamp = new Date().toLocaleString();

  // 1. Header & Title
  doc.setFontSize(20);
  doc.setTextColor(40);
  doc.text("Enterprise Revenue Report", 14, 22);

  doc.setFontSize(10);
  doc.setTextColor(100);
  doc.text(`Type: ${reportType}`, 14, 30);
  doc.text(`Generated on: ${timestamp}`, 14, 35);

  // 2. Data Table
  const tableColumn = ["Index", "Time", "Amount (USD)"];
  const tableRows = data.map((item, index) => [
    index + 1,
    item.time,
    `$${item.amount.toFixed(2)}`
  ]);

  doc.autoTable({
    head: [tableColumn],
    body: tableRows,
    startY: 45,
    theme: 'grid',
    headStyles: { fillColor: [35, 134, 54] }, // Matching your "Success" green
  });

  // 3. Summary Stat
  const total = data.reduce((sum, item) => sum + item.amount, 0);
  const finalY = doc.lastAutoTable.finalY || 45;
  doc.setFontSize(12);
  doc.setTextColor(40);
  doc.text(`Total Revenue in Report: $${total.toLocaleString()}`, 14, finalY + 10);

  // 4. Save the PDF
  doc.save(`Analytics_Report_${Date.now()}.pdf`);
};