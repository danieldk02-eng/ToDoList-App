package com.example.todolist.Adapter;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.AddNewTask;
import com.example.todolist.Model.ToDoItModel;
import com.example.todolist.R;
import com.example.todolist.Utils.DataBaseHandler;

import java.util.List;

public class ToDoItAdapter extends RecyclerView.Adapter<ToDoItAdapter.ViewHolder> {

    private List<ToDoItModel> todoItList;
    private final DataBaseHandler db;
    private final Context context;

    public ToDoItAdapter(DataBaseHandler db, Context context) {
        this.db = db;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.task_layout, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ToDoItModel item = todoItList.get(position);

        // Important : enlever le listener avant de modifier l’état
        holder.task.setOnCheckedChangeListener(null);

        holder.task.setText(item.getTask());
        holder.task.setChecked(toBoolean(item.getStatus()));

        holder.task.setOnCheckedChangeListener((compoundButton, isChecked) -> {
            // 1 = fait, 0 = pas fait
            db.updateStatus(item.getId(), isChecked ? 1 : 0);
        });
    }

    @Override
    public int getItemCount() {
        return todoItList == null ? 0 : todoItList.size();
    }

    private boolean toBoolean(int n) {
        return n != 0;
    }

    public void setTasks(List<ToDoItModel> todoItList) {
        this.todoItList = todoItList;
        notifyDataSetChanged();
    }

    public Context getContext() {
        return context;
    }

    public void deleteItem(int position) {
        ToDoItModel item = todoItList.get(position);
        db.deleteTask(item.getId());
        todoItList.remove(position);
        notifyItemRemoved(position);
    }

    public void editItem(int position) {
        ToDoItModel item = todoItList.get(position);
        Bundle bundle = new Bundle();
        bundle.putInt("id", item.getId());
        bundle.putString("task", item.getTask());

        AddNewTask fragment = new AddNewTask();
        fragment.setArguments(bundle);


        if (context instanceof androidx.appcompat.app.AppCompatActivity) {
            fragment.show(((androidx.appcompat.app.AppCompatActivity) context).getSupportFragmentManager(),
                    AddNewTask.TAG);
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox task;

        ViewHolder(View view) {
            super(view);
            task = view.findViewById(R.id.todoCheckBox);
        }
    }
}
