package com.velocity.bird.eclipse.ui.handlers;

import com.velocity.bird.eclipse.core.model.Bird;
import com.velocity.bird.eclipse.core.model.Sighting;
import com.velocity.bird.eclipse.core.service.BirdApiClient;
import com.velocity.bird.eclipse.ui.Activator;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.dialogs.TitleAreaDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.*;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.handlers.HandlerUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AddSightingHandler extends AbstractHandler {

    @Override
    public Object execute(ExecutionEvent event) throws ExecutionException {
        IWorkbenchWindow window = HandlerUtil.getActiveWorkbenchWindowChecked(event);
        new AddSightingDialog(window.getShell()).open();
        return null;
    }

    private static class AddSightingDialog extends TitleAreaDialog {

        private Combo birdCombo;
        private Text locationText;
        private Text dateText;
        private Text timeText;
        private Button okButton;
        private List<Bird> birds;

        AddSightingDialog(Shell parentShell) {
            super(parentShell);
        }

        @Override
        public void create() {
            super.create();
            setTitle("Add New Sighting");
            setMessage("Loading birds...");
            if (okButton != null) okButton.setEnabled(false);

            Shell shell = getShell();
            Job job = new Job("Loading birds...") {
                @Override
                protected IStatus run(IProgressMonitor monitor) {
                    try {
                        List<Bird> loaded = BirdApiClient.getInstance().getAllBirds();
                        Display.getDefault().asyncExec(() -> {
                            if (shell.isDisposed()) return;
                            birds = loaded;
                            if (birds.isEmpty()) {
                                setErrorMessage("No birds available. Please add a bird first.");
                            } else {
                                birds.forEach(b -> birdCombo.add(b.getName() + " (" + b.getColor() + ")"));
                                birdCombo.select(0);
                                setMessage("Enter the sighting details");
                                if (okButton != null) okButton.setEnabled(true);
                            }
                        });
                        return Status.OK_STATUS;
                    } catch (Exception e) {
                        Display.getDefault().asyncExec(() -> {
                            if (!shell.isDisposed()) {
                                setErrorMessage("Failed to load birds: " + e.getMessage());
                            }
                        });
                        return new Status(IStatus.ERROR, Activator.PLUGIN_ID,
                                "Failed to load birds: " + e.getMessage(), e);
                    }
                }
            };
            job.setUser(true);
            job.schedule();
        }

        @Override
        protected void configureShell(Shell shell) {
            super.configureShell(shell);
            shell.setText("Add Sighting");
        }

        @Override
        protected Control createDialogArea(Composite parent) {
            Composite area = (Composite) super.createDialogArea(parent);
            Composite container = new Composite(area, SWT.NONE);
            container.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
            container.setLayout(new GridLayout(2, false));

            createLabel(container, "Bird:");
            birdCombo = new Combo(container, SWT.DROP_DOWN | SWT.READ_ONLY);
            GridData gd = new GridData(SWT.FILL, SWT.CENTER, true, false);
            gd.widthHint = 250;
            birdCombo.setLayoutData(gd);

            createLabel(container, "Location:");
            locationText = createText(container);

            LocalDateTime now = LocalDateTime.now();

            createLabel(container, "Date (YYYY-MM-DD):");
            dateText = createText(container);
            dateText.setText(now.format(DateTimeFormatter.ISO_LOCAL_DATE));

            createLabel(container, "Time (HH:MM):");
            timeText = createText(container);
            timeText.setText(now.format(DateTimeFormatter.ofPattern("HH:mm")));

            return area;
        }

        @Override
        protected void createButtonsForButtonBar(Composite parent) {
            okButton = createButton(parent, IDialogConstants.OK_ID, "Add Sighting", true);
            okButton.setEnabled(false); // enabled once bird list is loaded
            createButton(parent, IDialogConstants.CANCEL_ID, IDialogConstants.CANCEL_LABEL, false);
        }

        @Override
        protected void okPressed() {
            if (birds == null || birdCombo.getSelectionIndex() < 0) {
                MessageDialog.openError(getShell(), "Validation Error", "Please select a bird!");
                return;
            }

            String location = locationText.getText().trim();
            String dateStr  = dateText.getText().trim();
            String timeStr  = timeText.getText().trim();

            if (location.isEmpty() || dateStr.isEmpty() || timeStr.isEmpty()) {
                MessageDialog.openError(getShell(), "Validation Error", "All fields are required!");
                return;
            }

            LocalDateTime dateTime;
            try {
                dateTime = LocalDateTime.parse(
                        dateStr + "T" + timeStr + ":00",
                        DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            } catch (DateTimeParseException e) {
                MessageDialog.openError(getShell(), "Validation Error",
                        "Invalid date or time format!\nUse YYYY-MM-DD for date and HH:MM for time.");
                return;
            }

            Bird selectedBird = birds.get(birdCombo.getSelectionIndex());
            Sighting sighting = new Sighting(selectedBird.getId(), location, dateTime);

            okButton.setEnabled(false);
            setMessage("Saving...");

            Shell shell = getShell();
            Job job = new Job("Adding sighting...") {
                @Override
                protected IStatus run(IProgressMonitor monitor) {
                    try {
                        Sighting created = BirdApiClient.getInstance().createSighting(sighting);
                        Display.getDefault().asyncExec(() -> {
                            if (!shell.isDisposed()) {
                                MessageDialog.openInformation(shell, "Success",
                                        "Sighting of '" + created.getBirdName() +
                                        "' at " + location + " added successfully!");
                                setReturnCode(OK);
                                close();
                            }
                        });
                        return Status.OK_STATUS;
                    } catch (Exception e) {
                        Display.getDefault().asyncExec(() -> {
                            if (!shell.isDisposed()) {
                                MessageDialog.openError(shell, "Error",
                                        "Failed to add sighting: " + e.getMessage());
                                okButton.setEnabled(true);
                                setMessage("Enter the sighting details");
                            }
                        });
                        return new Status(IStatus.ERROR, Activator.PLUGIN_ID,
                                "Failed to add sighting: " + e.getMessage(), e);
                    }
                }
            };
            job.setUser(true);
            job.schedule();
        }

        private static Label createLabel(Composite parent, String text) {
            Label label = new Label(parent, SWT.NONE);
            label.setText(text);
            return label;
        }

        private static Text createText(Composite parent) {
            Text text = new Text(parent, SWT.BORDER);
            GridData gd = new GridData(SWT.FILL, SWT.CENTER, true, false);
            gd.widthHint = 250;
            text.setLayoutData(gd);
            return text;
        }
    }
}
