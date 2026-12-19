package com.example.familybudgethome.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.familybudgethome.R;
import com.example.familybudgethome.activities.CreateJoinFamilyActivity;
import com.example.familybudgethome.activities.CreateJoinFamilyActivity;
import com.example.familybudgethome.data.local.SessionManager;
import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.databinding.FragmentFamilySettingsBinding;
import com.example.familybudgethome.dialogs.ConfirmDeleteFamilyDialog;
import com.example.familybudgethome.network.VolleySingleton;
import com.example.familybudgethome.utils.ApiErrorParser;
import com.example.familybudgethome.utils.Constants;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class FamilySettingsFragment extends Fragment {

    private static final String ARG_FAMILIA = "arg_familia";

    private FragmentFamilySettingsBinding binding;
    private Familia familia;

    public static FamilySettingsFragment newInstance(Familia familia) {
        FamilySettingsFragment fragment = new FamilySettingsFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_FAMILIA, familia);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            familia = (Familia) getArguments().getSerializable(ARG_FAMILIA);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFamilySettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String familyName = (familia != null && familia.getNome() != null) ? familia.getNome() : "Família Projeto";
        binding.etFamilyName.setText(familyName);
        binding.tvFamilySubtitle.setText(getString(R.string.family_settings_subtitle_format, familyName));

        SessionManager sessionManager = SessionManager.getInstance(requireContext());
        int currentUserId = sessionManager.getUserId();
        String currentUsername = sessionManager.getUsername();

        boolean isOwner = false;
        if (familia != null && familia.getOwner() != null) {
            isOwner = (familia.getOwner().getId() == currentUserId) ||
                      (currentUsername != null && currentUsername.equalsIgnoreCase(familia.getOwner().getUsername()));
        }

        binding.btnDeleteFamily.setEnabled(isOwner);
        binding.btnDeleteFamily.setAlpha(isOwner ? 1.0f : 0.5f);
        binding.etFamilyName.setEnabled(isOwner);
        binding.btnSaveChanges.setEnabled(isOwner);

        final boolean isOwnerFinal = isOwner;
        binding.btnDeleteFamily.setOnClickListener(v -> {
            if (isOwnerFinal) {
                showDeleteConfirmationDialog();
            } else {
                Toast.makeText(requireContext(), "Apenas o líder criador pode eliminar a família", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDeleteConfirmationDialog() {
        if (getActivity() == null) return;
        String familyName = String.valueOf(binding.etFamilyName.getText()).trim();
        ConfirmDeleteFamilyDialog.show(requireActivity(), familyName, this::deleteFamily);
    }

    private void deleteFamily() {
        if (getContext() == null) return;

        int familyId = (familia != null) ? familia.getId() : -1;
        if (familyId == -1) {
            showGlobalError("Não está em nenhuma família");
            return;
        }

        String url = Constants.getBaseUrl(requireContext()) + "/familia" + "/" + familyId;

        Log.d("FAMILY_SETTINGS", "Deleting family request to URL: " + url);

        binding.btnDeleteFamily.setEnabled(false);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        if (binding != null) {
                            binding.btnDeleteFamily.setEnabled(true);
                        }

                        if (getContext() == null) return;

                        String message = response.optString("message");
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();

                        SessionManager.getInstance(requireContext()).clearFamilia();

                        Intent intent = new Intent(requireContext(), CreateJoinFamilyActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        if (getActivity() != null) {
                            getActivity().finish();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        if (binding != null) {
                            binding.btnDeleteFamily.setEnabled(true);
                        }
                        if (getContext() == null) return;
                        String parsedError = ApiErrorParser.getMessage(volleyError);
                        showGlobalError(parsedError);
                        Toast.makeText(requireContext(), parsedError, Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                if (getContext() != null) {
                    String token = SessionManager.getInstance(requireContext()).getToken();
                    if (token != null && !token.isEmpty()) {
                        headers.put("Authorization", "Bearer " + token);
                    }
                }
                return headers;
            }
        };

        VolleySingleton.getInstance(requireContext()).addToRequestQueue(request);
    }

    private void showGlobalError(String message) {
        if (binding != null) {
            binding.tvError.setText(message);
            binding.tvError.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
