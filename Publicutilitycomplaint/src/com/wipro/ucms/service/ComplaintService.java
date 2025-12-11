package com.wipro.ucms.service;

import java.util.ArrayList;

import com.wipro.ucms.entity.*;
import com.wipro.ucms.util.*;

public class ComplaintService {

    private ArrayList<Complaint> complaints;
    private ArrayList<Technician> technicians;
    private ArrayList<ComplaintUpdate> updates;

    public ComplaintService(ArrayList<Complaint> complaints,
                            ArrayList<Technician> technicians,
                            ArrayList<ComplaintUpdate> updates) {
        this.complaints = complaints;
        this.technicians = technicians;
        this.updates = updates;
    }
    public void registerComplaint(Complaint c) {
        c.setStatus("OPEN");
        complaints.add(c);
    }
    public Complaint findComplaint(String complaintId)
            throws ComplaintNotFoundException {
        for (Complaint c : complaints) {
            if (c.getComplaintid().equals(complaintId)) return c;
        }
        throw new ComplaintNotFoundException("Complaint ID not found: " + complaintId);
    }

    public Technician findTechnician(String technicianId)
            throws TechnicianNotFoundException {
        for (Technician t : technicians) {
            if (t.getTechnicianId().equals(technicianId)) return t;
        }
        throw new TechnicianNotFoundException("Technician ID not found: " + technicianId);
    }
    public void assignTechnician(String complaintId, String technicianId)
            throws ComplaintNotFoundException, TechnicianNotFoundException {

        Complaint complaint = findComplaint(complaintId);
        Technician tech = findTechnician(technicianId);

        complaint.setTechnicianId(tech.getTechnicianId());
        complaint.setStatus("IN_PROGRESS");
    }

    public void updateComplaintStatus(String complaintId, String newStatus)
            throws ComplaintNotFoundException, InvalidComplaintOperationException {

        Complaint c = findComplaint(complaintId);

        if (newStatus.equals("CLOSED") && !c.getStatus().equals("RESOLVED"))
            throw new InvalidComplaintOperationException("Cannot close complaint before resolving!");

        c.setStatus(newStatus);
    }

    public void addComplaintUpdate(ComplaintUpdate update)
            throws ComplaintNotFoundException {

        findComplaint(update.getComplaintId()); // validate
        updates.add(update);
    }

    public ArrayList<ComplaintUpdate> getComplaintHistory(String complaintId)
            throws ComplaintNotFoundException {

        findComplaint(complaintId);

        ArrayList<ComplaintUpdate> history = new ArrayList<>();
        for (ComplaintUpdate u : updates) {
            if (u.getComplaintId().equals(complaintId)) history.add(u);
        }
        return history;
    }

    public String generateComplaintSummary(String complaintId)
            throws ComplaintNotFoundException {

        Complaint c = findComplaint(complaintId);

        StringBuilder sb = new StringBuilder();
        sb.append("Complaint ID: ").append(c.getComplaintid()).append("\n");
        sb.append("Citizen: ").append(c.getCitizenName()).append("\n");
        sb.append("Category: ").append(c.getCategory()).append("\n");
        sb.append("Description: ").append(c.getDescription()).append("\n");
        sb.append("Status: ").append(c.getStatus()).append("\n");
        sb.append("Technician Assigned: ").append(c.getTechnicianId()).append("\n");

        return sb.toString();
    }
}
