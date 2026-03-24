package com.velocity.bird.eclipse.ui.views;

import com.velocity.bird.eclipse.core.model.Sighting;
import com.velocity.bird.eclipse.core.service.BirdApiClient;
import com.velocity.bird.eclipse.ui.Activator;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.*;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.*;
import org.eclipse.ui.part.ViewPart;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SightingListView extends ViewPart {

    public static final String ID = "com.velocity.bird.eclipse.ui.views.SightingListView";

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private TableViewer tableViewer;
    private List<Sighting> sightings = new ArrayList<>();

    @Override
    public void createPartControl(Composite parent) {
        parent.setLayout(new GridLayout(1, false));
        createToolbar(parent);

        tableViewer = new TableViewer(parent,
                SWT.MULTI | SWT.H_SCROLL | SWT.V_SCROLL | SWT.FULL_SELECTION | SWT.BORDER);
        createColumns();

        Table table = tableViewer.getTable();
        table.setHeaderVisible(true);
        table.setLinesVisible(true);
        table.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));

        tableViewer.setContentProvider(ArrayContentProvider.getInstance());
        tableViewer.setInput(sightings);

        loadSightings();
    }

    private void createToolbar(Composite parent) {
        Composite toolbar = new Composite(parent, SWT.NONE);
        toolbar.setLayout(new GridLayout(2, false));
        toolbar.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

        Button refreshButton = new Button(toolbar, SWT.PUSH);
        refreshButton.setText("Refresh");
        refreshButton.addListener(SWT.Selection, e -> loadSightings());

        Button deleteButton = new Button(toolbar, SWT.PUSH);
        deleteButton.setText("Delete Selected");
        deleteButton.addListener(SWT.Selection, e -> deleteSelectedSighting());
    }

    private void createColumns() {
        String[] titles = { "Bird Name", "Location", "Date & Time" };
        int[] widths     = { 200,         250,        200 };

        for (int i = 0; i < titles.length; i++) {
            TableViewerColumn col = new TableViewerColumn(tableViewer, SWT.NONE);
            col.getColumn().setText(titles[i]);
            col.getColumn().setWidth(widths[i]);
            col.getColumn().setResizable(true);
            col.getColumn().setMoveable(true);

            final int idx = i;
            col.setLabelProvider(new ColumnLabelProvider() {
                @Override
                public String getText(Object element) {
                    Sighting s = (Sighting) element;
                    switch (idx) {
                        case 0: return s.getBirdName();
                        case 1: return s.getLocation();
                        case 2: return s.getDateTime().format(DATE_FORMATTER);
                        default: return "";
                    }
                }
            });
        }
    }

    private void loadSightings() {
        Job job = new Job("Loading sightings...") {
            @Override
            protected IStatus run(IProgressMonitor monitor) {
                try {
                    List<Sighting> loaded = BirdApiClient.getInstance().getAllSightings();
                    Display.getDefault().asyncExec(() -> {
                        if (!tableViewer.getControl().isDisposed()) {
                            sightings = loaded;
                            tableViewer.setInput(sightings);
                            tableViewer.refresh();
                        }
                    });
                    return Status.OK_STATUS;
                } catch (Exception e) {
                    return new Status(IStatus.ERROR, Activator.PLUGIN_ID,
                            "Failed to load sightings: " + e.getMessage(), e);
                }
            }
        };
        job.setUser(true);
        job.schedule();
    }

    private void deleteSelectedSighting() {
        IStructuredSelection selection = tableViewer.getStructuredSelection();
        if (selection.isEmpty()) {
            MessageDialog.openInformation(getSite().getShell(), "No Selection",
                    "Please select a sighting to delete.");
            return;
        }

        Sighting sighting = (Sighting) selection.getFirstElement();
        if (!MessageDialog.openConfirm(getSite().getShell(), "Confirm Delete",
                "Are you sure you want to delete the sighting of '" +
                sighting.getBirdName() + "' at " + sighting.getLocation() + "?")) {
            return;
        }

        Shell shell = getSite().getShell();
        Job job = new Job("Deleting sighting...") {
            @Override
            protected IStatus run(IProgressMonitor monitor) {
                try {
                    BirdApiClient.getInstance().deleteSighting(sighting.getId());
                    Display.getDefault().asyncExec(() -> {
                        if (!shell.isDisposed()) {
                            MessageDialog.openInformation(shell, "Success",
                                    "Sighting deleted successfully!");
                            loadSightings();
                        }
                    });
                    return Status.OK_STATUS;
                } catch (Exception e) {
                    return new Status(IStatus.ERROR, Activator.PLUGIN_ID,
                            "Failed to delete sighting: " + e.getMessage(), e);
                }
            }
        };
        job.setUser(true);
        job.schedule();
    }

    @Override
    public void setFocus() {
        tableViewer.getControl().setFocus();
    }
}
