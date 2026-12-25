package com.example.familybudgethome.utils.listeners;

import com.example.familybudgethome.data.models.User;

import java.util.ArrayList;

public interface MembersListener {
    void onRefreshMembersList(ArrayList<User> members);
}
