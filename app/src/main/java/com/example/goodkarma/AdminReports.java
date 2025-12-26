package com.example.goodkarma;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.example.goodkarma.databinding.FragmentAdminReportsBinding;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import com.itextpdf.text.Document;

import java.io.File;
import java.io.FileOutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdminReports extends Fragment {

    private FragmentAdminReportsBinding binding;
    private FirebaseFirestore db;
    private BarChart donationsChart;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAdminReportsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        donationsChart = binding.donationsChart;

        if (donationsChart == null) {
            Log.e("AdminReports", "BarChart is null!");
            return;
        }

        configureChart();
        loadDonationData();

        binding.dowloadPdfBtn.setOnClickListener(v -> generateDonationPDF());
    }

    private void configureChart() {
        donationsChart.setTouchEnabled(true);
        donationsChart.setDragEnabled(true);
        donationsChart.setScaleEnabled(true);
        donationsChart.setPinchZoom(true);

        XAxis xAxis = donationsChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                long timestamp = (long) value;
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM", Locale.getDefault());
                return sdf.format(new Date(timestamp));
            }
        });

        donationsChart.getAxisLeft().setGranularity(1f);
        donationsChart.getAxisRight().setEnabled(false);
    }

    private void loadDonationData() {
        if (db == null) {
            Log.e("AdminReports", "FirebaseFirestore instance is null!");
            return;
        }


        long currentTime = System.currentTimeMillis();
        long twoWeeksAgo = currentTime - (14 * 24 * 60 * 60 * 1000L);

        db.collection("donationpayments")
                .whereGreaterThanOrEqualTo("timestamp", String.valueOf(twoWeeksAgo))
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        Map<String, Float> donationsPerDay = new HashMap<>();

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            try {
                                String timestampStr = document.getString("timestamp");
                                Long amount = document.getLong("amount");

                                if (timestampStr == null || amount == null) {
                                    Log.e("AdminReports", "Missing timestamp or amount in document");
                                    continue;
                                }

                                long timestamp = Long.parseLong(timestampStr);


                                String day = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                        .format(new Date(timestamp));


                                if (donationsPerDay.containsKey(day)) {
                                    donationsPerDay.put(day, donationsPerDay.get(day) + amount);
                                } else {
                                    donationsPerDay.put(day, (float) amount);
                                }
                            } catch (Exception e) {
                                Log.e("AdminReports", "Error parsing donation data", e);
                            }
                        }


                        List<Map.Entry<String, Float>> sortedEntries = new ArrayList<>(donationsPerDay.entrySet());
                        sortedEntries.sort((entry1, entry2) -> {
                            try {
                                Date date1 = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(entry1.getKey());
                                Date date2 = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(entry2.getKey());
                                return date1.compareTo(date2);
                            } catch (ParseException e) {
                                Log.e("AdminReports", "Error sorting dates", e);
                                return 0;
                            }
                        });

                        List<BarEntry> entries = new ArrayList<>();
                        List<String> labels = new ArrayList<>();

                        int index = 0;
                        for (Map.Entry<String, Float> entry : sortedEntries) {
                            try {
                                long timestamp = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                        .parse(entry.getKey()).getTime();
                                entries.add(new BarEntry(index, entry.getValue()));
                                labels.add(entry.getKey());
                                index++;
                            } catch (ParseException e) {
                                Log.e("AdminReports", "Error parsing date", e);
                            }
                        }

                        if (!entries.isEmpty()) {
                            BarDataSet dataSet = new BarDataSet(entries, "Donations per Day");
                            dataSet.setColor(getResources().getColor(R.color.pink));
                            dataSet.setValueTextSize(10f);

                            BarData barData = new BarData(dataSet);
                            donationsChart.setData(barData);

                            XAxis xAxis = donationsChart.getXAxis();
                            xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));

                            donationsChart.invalidate();
                        } else {
                            Log.e("AdminReports", "No valid data to display on the chart");
                        }
                    } else {
                        Log.e("AdminReports", "Error loading donation data", task.getException());
                        Toast.makeText(requireContext(), "Failed to load donation data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void generateDonationPDF() {
        if (db == null) {
            Log.e("AdminReports", "FirebaseFirestore instance is null!");
            return;
        }

        long currentTime = System.currentTimeMillis();
        long thirtyDaysAgo = currentTime - (30L * 24 * 60 * 60 * 1000); // 30 days in milliseconds

        db.collection("donationpayments")
                .whereGreaterThanOrEqualTo("timestamp", String.valueOf(thirtyDaysAgo))
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        Document pdfDoc = new Document();
                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                        File pdfFile = new File(downloadsDir, "DonationReport.pdf");

                        try {
                            PdfWriter.getInstance(pdfDoc, new FileOutputStream(pdfFile));
                            pdfDoc.open();

                            pdfDoc.add(new Paragraph("Donation Report - Last 30 Days\n\n"));

                            PdfPTable table = new PdfPTable(3);
                            table.addCell("Donation ID");
                            table.addCell("Date");
                            table.addCell("Amount (LKR)");

                            float totalAmount = 0;

                            for (QueryDocumentSnapshot document : task.getResult()) {
                                try {
                                    String donationId = document.getId();
                                    String timestampStr = document.getString("timestamp");
                                    Long amount = document.getLong("amount");

                                    if (timestampStr == null || amount == null) continue;

                                    long timestamp = Long.parseLong(timestampStr);

                                    String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                            .format(new Date(timestamp));

                                    table.addCell(donationId);
                                    table.addCell(date);
                                    table.addCell(String.valueOf(amount));

                                    totalAmount += amount;

                                } catch (Exception e) {
                                    Log.e("AdminReports", "Error parsing donation data", e);
                                }
                            }

                            pdfDoc.add(table);

                            pdfDoc.add(new Paragraph("\nTotal Donations: LKR " + totalAmount));
                            pdfDoc.close();

                            Toast.makeText(requireContext(), "PDF Generated: " + pdfFile.getAbsolutePath(), Toast.LENGTH_LONG).show();
                            openPdfFile(pdfFile);

                        } catch (Exception e) {
                            Log.e("AdminReports", "Error generating PDF", e);
                            Toast.makeText(requireContext(), "Error generating PDF", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e("AdminReports", "Error loading donation data", task.getException());
                        Toast.makeText(requireContext(), "Failed to load donation data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void openPdfFile(File pdfFile) {
        Uri fileUri = FileProvider.getUriForFile(requireContext(), requireContext().getPackageName() + ".provider", pdfFile);

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(fileUri, "application/pdf");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            requireContext().startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), "No application available to view PDF", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}