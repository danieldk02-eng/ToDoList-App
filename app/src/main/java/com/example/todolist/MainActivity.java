package com.example.todolist;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.Adapter.ToDoItAdapter;
import com.example.todolist.Model.ToDoItModel;
import com.example.todolist.Utils.DataBaseHandler;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity implements DialogCloseListener {

    private RecyclerView tasksRecyclerView;
    private ToDoItAdapter tasksAdapter;
    private FloatingActionButton fab;
    private List<ToDoItModel> taskList;
    private DataBaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Masquer la barre d’action si elle existe
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Utiliser le Singleton pour la DB
        db = DataBaseHandler.getInstance(this);
        db.openDatabase();

        // Initialisation RecyclerView + Adapter
        tasksRecyclerView = findViewById(R.id.tasksRecyclerView);
        tasksRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        tasksAdapter = new ToDoItAdapter(db, this);
        tasksRecyclerView.setAdapter(tasksAdapter);

        // Ajout du swipe pour supprimer/modifier
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new RecyclerItemTouchHelper(tasksAdapter));
        itemTouchHelper.attachToRecyclerView(tasksRecyclerView);

        // Charger les tâches depuis la DB
        loadTasksFromDatabase();

        // FloatingActionButton → Ajouter une nouvelle tâche
        fab = findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AddNewTask.newInstance().show(getSupportFragmentManager(), AddNewTask.TAG);
            }
        });

        // Gestion des insets système (barres de statut/navigation)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }


    private void loadTasksFromDatabase() {
        taskList = db.getAllTasks();
        Collections.reverse(taskList);
        tasksAdapter.setTasks(taskList);
    }


    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }


    @Override
    public void handleDialogClose(DialogInterface dialog) {
        loadTasksFromDatabase();
    }
}