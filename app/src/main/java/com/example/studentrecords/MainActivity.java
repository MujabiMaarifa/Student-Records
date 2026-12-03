package com.example.studentrecords;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class MainActivity extends AppCompatActivity {
    // Reference to the "students" collection in Cloud Firestore
    private CollectionReference students;
    private EditText etRegNo, etName, etCourse, etYear;
    private TextView tvOutput;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
// Keep content clear of the status and navigation bars
        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        students = FirebaseFirestore.getInstance().collection("students");
        etRegNo = findViewById(R.id.etRegNo);
        etName = findViewById(R.id.etName);
        etCourse = findViewById(R.id.etCourse);
        etYear = findViewById(R.id.etYear);
        tvOutput = findViewById(R.id.tvOutput);
        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnRead = findViewById(R.id.btnRead);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);
        btnAdd.setOnClickListener(v -> addStudent());
        btnRead.setOnClickListener(v -> readStudent());
        btnUpdate.setOnClickListener(v -> updateStudent());
        btnDelete.setOnClickListener(v -> deleteStudent());
    }
    @Override
    protected void onStart() {
        super.onStart();
        listenToAllStudents();
    }
    // ---------- CREATE ----------
    private void addStudent() {
        Student student = studentFromForm();
        if (student == null) return;
        DocumentReference doc = students.document(student.getRegNo());
// Check first, so an existing student is not overwritten by set()
        doc.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                toast(student.getRegNo() + " already exists. Use Update.");
                return;
            }
            doc.set(student)
                    .addOnSuccessListener(unused -> toast("Student added"))
                    .addOnFailureListener(e -> toast("Add failed: " + e.getMessage()));
        }).addOnFailureListener(e -> toast("Add failed: " + e.getMessage()));
    }
    // ---------- READ: one student ----------
    private void readStudent() {
        String regNo = regNoOrNull();
        if (regNo == null) return;
        students.document(regNo).get()
                .addOnSuccessListener(snapshot -> {
                    Student s = snapshot.toObject(Student.class);
                    if (s == null) {
                        toast("No student with number " + regNo);
                    } else {
                        etName.setText(s.getName());
                        etCourse.setText(s.getCourse());
                        etYear.setText(String.valueOf(s.getYear()));
                    }
                })
                .addOnFailureListener(e -> toast("Read failed: " + e.getMessage()));
    }
    // ---------- READ: all students, in real time ----------
    private void listenToAllStudents() {
// Passing "this" removes the listener automatically in onStop()
        students.orderBy("regNo")
                .addSnapshotListener(this, (snap, e) -> {
                    if (e != null || snap == null) {
                        tvOutput.setText("Could not load students: "
                                + (e != null ? e.getMessage() : ""));
                        return;
                    }
                    List<Student> list = snap.toObjects(Student.class);
                    if (list.isEmpty()) {
                        tvOutput.setText("No students yet.");
                        return;
                    }
                    StringBuilder sb = new StringBuilder();
                    for (Student s : list) {
                        sb.append(s.getRegNo()).append(" ")
                                .append(s.getName()).append(" ")
                                .append(s.getCourse()).append(" Yr ")
                                .append(s.getYear()).append("\n");
                    }
                    tvOutput.setText(sb.toString());
                });
    }
    // ---------- UPDATE ----------
    private void updateStudent() {
        Student student = studentFromForm();
        if (student == null) return;
        Map<String, Object> changes = new HashMap<>();
        changes.put("name", student.getName());
        changes.put("course", student.getCourse());
        changes.put("year", student.getYear());
        students.document(student.getRegNo()).update(changes)
                .addOnSuccessListener(unused ->
                        toast("Student " + student.getRegNo() + " updated"))
                .addOnFailureListener(e -> toast("Update failed: " + e.getMessage()));
    }
    // ---------- DELETE ----------
    private void deleteStudent() {
        String regNo = regNoOrNull();
        if (regNo == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Delete student " + regNo + "?")
                .setMessage("This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) ->
                        students.document(regNo).delete()
                                .addOnSuccessListener(unused -> {
                                    toast("Student " + regNo + " deleted");
                                    clearForm();
                                })
                                .addOnFailureListener(e ->
                                        toast("Delete failed: " + e.getMessage())))
                .setNegativeButton("Cancel", null)
                .show();
    }
    // ---------- Helpers ----------
    private String regNoOrNull() {
        String regNo = etRegNo.getText().toString().trim();
        if (regNo.isEmpty()) {
            etRegNo.setError("Required");
            return null;
        }
        if (regNo.contains("/")) {
            etRegNo.setError("Use - instead of /");
            return null;
        }
        return regNo;
    }
    private Student studentFromForm() {
        String regNo = regNoOrNull();
        if (regNo == null) return null;
        String name = etName.getText().toString().trim();
        String course = etCourse.getText().toString().trim();
        int year;
        try {
            year = Integer.parseInt(etYear.getText().toString().trim());
        } catch (NumberFormatException ex) {
            year = 0;
        }
        if (name.isEmpty()) { etName.setError("Required"); return null; }
        if (course.isEmpty()) { etCourse.setError("Required"); return null; }
        if (year < 1 || year > 6) { etYear.setError("Enter 1 to 6"); return null; }
        return new Student(regNo, name, course, year);
    }
    private void clearForm() {
        etRegNo.setText("");
        etName.setText("");
        etCourse.setText("");
        etYear.setText("");
    }
    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}