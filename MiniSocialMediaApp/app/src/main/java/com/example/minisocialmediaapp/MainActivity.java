package com.example.minisocialmediaapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.ScrollingMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private DatabaseReference chatRef;

    private TextView tvWelcomeUser, tvChatMessages;
    private EditText etPostText, etChatMessage;
    private Button btnPublishPost, btnSendChat, btnLogout;
    private RecyclerView rvPosts;

    private final List<PostItem> posts = new ArrayList<>();
    private PostAdapter postAdapter;
    private String currentUserName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();
        chatRef = FirebaseDatabase.getInstance().getReference("chats").child("global");

        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvChatMessages = findViewById(R.id.tvChatMessages);
        tvChatMessages.setMovementMethod(new ScrollingMovementMethod());
        etPostText = findViewById(R.id.etPostText);
        etChatMessage = findViewById(R.id.etChatMessage);
        btnPublishPost = findViewById(R.id.btnPublishPost);
        btnSendChat = findViewById(R.id.btnSendChat);
        btnLogout = findViewById(R.id.btnLogout);
        rvPosts = findViewById(R.id.rvPosts);

        rvPosts.setLayoutManager(new LinearLayoutManager(this));
        postAdapter = new PostAdapter(posts);
        rvPosts.setAdapter(postAdapter);

        currentUserName = user.getEmail() != null ? user.getEmail() : "مستخدم";
        tvWelcomeUser.setText(currentUserName);

        loadUserName(user.getUid());
        listenToPosts();
        listenToChat();

        btnPublishPost.setOnClickListener(v -> publishPost(user));
        btnSendChat.setOnClickListener(v -> sendChatMessage());
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadUserName(String uid) {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String name = doc.getString("name");
                        if (!TextUtils.isEmpty(name)) {
                            currentUserName = name;
                            tvWelcomeUser.setText(name);
                        }
                    }
                });
    }

    private void publishPost(FirebaseUser user) {
        String content = etPostText.getText().toString().trim();
        if (TextUtils.isEmpty(content)) {
            etPostText.setError("اكتبي نص المنشور");
            return;
        }

        Map<String, Object> postMap = new HashMap<>();
        postMap.put("uid", user.getUid());
        postMap.put("authorName", currentUserName);
        postMap.put("content", content);
        postMap.put("createdAt", System.currentTimeMillis());

        db.collection("posts").add(postMap)
                .addOnSuccessListener(ref -> {
                    etPostText.setText("");
                    Toast.makeText(this, "تم نشر المنشور", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void listenToPosts() {
        db.collection("posts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) {
                        return;
                    }
                    posts.clear();
                    for (QueryDocumentSnapshot doc : value) {
                        String author = doc.getString("authorName");
                        String content = doc.getString("content");
                        posts.add(new PostItem(
                                author != null ? author : "مستخدم",
                                content != null ? content : ""
                        ));
                    }
                    postAdapter.notifyDataSetChanged();
                });
    }

    private void sendChatMessage() {
        String msg = etChatMessage.getText().toString().trim();
        if (TextUtils.isEmpty(msg)) {
            return;
        }

        Map<String, Object> messageMap = new HashMap<>();
        messageMap.put("sender", currentUserName);
        messageMap.put("text", msg);
        messageMap.put("timestamp", System.currentTimeMillis());

        chatRef.push().setValue(messageMap)
                .addOnSuccessListener(unused -> etChatMessage.setText(""));
    }

    private void listenToChat() {
        chatRef.limitToLast(30).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                StringBuilder builder = new StringBuilder();
                for (DataSnapshot child : snapshot.getChildren()) {
                    String sender = child.child("sender").getValue(String.class);
                    String text = child.child("text").getValue(String.class);
                    if (text != null) {
                        builder.append(sender != null ? sender : "مستخدم")
                                .append(": ")
                                .append(text)
                                .append("\n");
                    }
                }
                tvChatMessages.setText(builder.toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private static class PostItem {
        final String author;
        final String content;

        PostItem(String author, String content) {
            this.author = author;
            this.content = content;
        }
    }

    private static class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {

        private final List<PostItem> items;

        PostAdapter(List<PostItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_post, parent, false);
            return new PostViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
            PostItem item = items.get(position);
            holder.tvAuthor.setText(item.author);
            holder.tvContent.setText(item.content);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class PostViewHolder extends RecyclerView.ViewHolder {
            final TextView tvAuthor;
            final TextView tvContent;

            PostViewHolder(@NonNull View itemView) {
                super(itemView);
                tvAuthor = itemView.findViewById(R.id.tvPostAuthor);
                tvContent = itemView.findViewById(R.id.tvPostContent);
            }
        }
    }
}