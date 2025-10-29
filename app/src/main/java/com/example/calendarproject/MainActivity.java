package com.example.calendarproject;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    CalendarView calendarView;
    RecyclerView recyclerView;
    TextAdapter textAdapter;
    Button button;
    String date; //variable that holds currently selected date
    ArrayList<String> dates; //list of dates, corresponds with list of events
    ArrayList<ArrayList<String>> myEvents; //list of list of events, corresponds to dates

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        calendarView = findViewById(R.id.calendarView);
        button = findViewById(R.id.button);
        recyclerView = findViewById(R.id.recyclerView);

        dates = new ArrayList<String>();
        myEvents = new ArrayList<ArrayList<String>>();

        calendarView.setDate(System.currentTimeMillis());
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(calendarView.getDate());
        date = calendar.get(Calendar.YEAR) + "-" + (calendar.get(Calendar.MONTH) + 1) + "-" + calendar.get(Calendar.DAY_OF_MONTH); //setting date to today

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        textAdapter = new TextAdapter(new ArrayList<String>());
        recyclerView.setAdapter(textAdapter);
        updateRecyclerView(); //update recycler view for the current date

        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int dayOfMonth) {
                date = year + "-" + (month + 1) + "-" + dayOfMonth;

                textAdapter = new TextAdapter(new ArrayList<String>());
                recyclerView.setAdapter(textAdapter);
                updateRecyclerView(); //update recycler view everytime date changes
            }
        });

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EditText text = new EditText(MainActivity.this);

                new AlertDialog.Builder(MainActivity.this).setTitle("What calendar event do you want to enter?").setView(text).setPositiveButton("Add Event", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (dates.indexOf(date) != -1) {
                            int index = dates.indexOf(date);
                            ArrayList<String> eventsOnDate = myEvents.get(index); //if date exists, get date's existing events
                            eventsOnDate.add(text.getText().toString()); //add new event to date's existing events
                            myEvents.set(index, eventsOnDate);
                        }
                        else {
                            dates.add(date);
                            ArrayList<String> eventsOnDate = new ArrayList<String>(); //if date doesn't exist, make events list for date
                            eventsOnDate.add(text.getText().toString()); //add date's first event yet
                            myEvents.add(eventsOnDate);
                        }
                        textAdapter.updateEvents(myEvents.get(dates.indexOf(date))); //update date's events

                        updateRecyclerView(); //update recycler view everytime an event is added
                    }
                }).setNegativeButton("Cancel Event", null).show();
            }
        });
    }

    private void updateRecyclerView() {
        if (dates.indexOf(date) != -1) {
            int index = dates.indexOf(date);
            textAdapter.updateEvents(myEvents.get(index)); //if date exists, update events with existing events
        }
        else {
            textAdapter.updateEvents(new ArrayList<String>()); //if date doesn't exist, update events with empty list
        }
    }

    public class TextAdapter extends RecyclerView.Adapter<TextAdapter.EventsHolder> {
        List<String> events; //list of events on a particular date

        public TextAdapter(List<String> events) {
            this.events = events;
        }

        public void updateEvents(List<String> events) {
            this.events = events;
            notifyDataSetChanged(); //show changes in events
        }
        public class EventsHolder extends RecyclerView.ViewHolder {
            TextView textView; //textview for each individual event

            public EventsHolder(View event) {
                super(event);
                textView = event.findViewById(R.id.textView);
            }

            public TextView getTextView() {
                return textView;
            }
        }

        public EventsHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) { //override 1/3
            View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.custom_layout, viewGroup, false); //apply custom layout for each individual event
            return new EventsHolder(view);
        }

        public void onBindViewHolder(EventsHolder eventsHolder, final int position) { //override 2/3
            eventsHolder.getTextView().setText(events.get(position)); //show the events
        }

        public int getItemCount() { //override 3/3
            return events.size();
        }
    }
}