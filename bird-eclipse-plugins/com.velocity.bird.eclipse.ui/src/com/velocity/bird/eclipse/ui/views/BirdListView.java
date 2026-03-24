package com.velocity.bird.eclipse.ui.views;

import com.velocity.bird.eclipse.core.model.Bird;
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

import java.util.ArrayList;
import java.util.List;

public class BirdListView extends ViewPart {

    public static final String ID = "com.velocity.bird.eclipse.ui.views.BirdListView";

    private TableViewer tableViewer;
    private List<Bird> birds = new ArrayList<>();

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
        tableViewer.setInput(birds);

        loadBirds();
    }

    private void createToolbar(Composite parent) {
        Composite toolbar = new Composite(parent, SWT.NONE);
        toolbar.setLayout(new GridLayout(2, false));
        toolbar.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

        Button refreshButton = new Button(toolbar, SWT.PUSH);
        refreshButton.setText("Refresh");
        refreshButton.addListener(SWT.Selection, e -> loadBirds());

        Button deleteButton = new Button(toolbar, SWT.PUSH);
        deleteButton.setText("Delete Selected");
        deleteButton.addListener(SWT.Selection, e -> deleteSelectedBird());
    }

    private void createColumns() {
        String[] titles = { "Name", "Color", "Weight (g)", "Height (cm)" };
        int[] widths     = { 200,    150,     100,          100 };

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
                    Bird b = (Bird) element;
                    switch (idx) {
                        case 0: return b.getName();
                        case 1: return b.getColor();
                        case 2: return String.format("%.1f", b.getWeight());
                        case 3: return String.format("%.1f", b.getHeight());
                        default: return "";
                    }
                }
            });
        }
    }

    private void loadBirds() {
        Job job = new Job("Loading birds...") {
            @Override
            protected IStatus run(IProgressMonitor monitor) {
                try {
                    List<Bird> loaded = BirdApiClient.getInstance().getAllBirds();
                    Display.getDefault().asyncExec(() -> {
                        if (!tableViewer.getControl().isDisposed()) {
                            birds = loaded;
                            tableViewer.setInput(birds);
                            tableViewer.refresh();
                        }
                    });
                    return Status.OK_STATUS;
                } catch (Exception e) {
                    return new Status(IStatus.ERROR, Activator.PLUGIN_ID,
                            "Failed to load birds: " + e.getMessage(), e);
                }
            }
        };
        job.setUser(true);
        job.schedule();
    }

    private void deleteSelectedBird() {
        IStructuredSelection selection = tableViewer.getStructuredSelection();
        if (selection.isEmpty()) {
            MessageDialog.openInformation(getSite().getShell(), "No Selection",
                    "Please select a bird to delete.");
            return;
        }

        Bird bird = (Bird) selection.getFirstElement();
        if (!MessageDialog.openConfirm(getSite().getShell(), "Confirm Delete",
                "Are you sure you want to delete bird '" + bird.getName() + "'?")) {
            return;
        }

        Shell shell = getSite().getShell();
        Job job = new Job("Deleting bird...") {
            @Override
            protected IStatus run(IProgressMonitor monitor) {
                try {
                    BirdApiClient.getInstance().deleteBird(bird.getId());
                    Display.getDefault().asyncExec(() -> {
                        if (!shell.isDisposed()) {
                            MessageDialog.openInformation(shell, "Success",
                                    "Bird deleted successfully!");
                            loadBirds();
                        }
                    });
                    return Status.OK_STATUS;
                } catch (Exception e) {
                    return new Status(IStatus.ERROR, Activator.PLUGIN_ID,
                            "Failed to delete bird: " + e.getMessage(), e);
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
