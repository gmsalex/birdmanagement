package com.velocity.bird.eclipse.ui.handlers;

import com.velocity.bird.eclipse.core.model.Bird;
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

public class AddBirdHandler extends AbstractHandler {

    @Override
    public Object execute(ExecutionEvent event) throws ExecutionException {
        IWorkbenchWindow window = HandlerUtil.getActiveWorkbenchWindowChecked(event);
        new AddBirdDialog(window.getShell()).open();
        return null;
    }

    private static class AddBirdDialog extends TitleAreaDialog {

        private Text nameText;
        private Text colorText;
        private Text weightText;
        private Text heightText;
        private Button okButton;

        AddBirdDialog(Shell parentShell) {
            super(parentShell);
        }

        @Override
        public void create() {
            super.create();
            setTitle("Add New Bird");
            setMessage("Enter the bird's details");
        }

        @Override
        protected void configureShell(Shell shell) {
            super.configureShell(shell);
            shell.setText("Add Bird");
        }

        @Override
        protected Control createDialogArea(Composite parent) {
            Composite area = (Composite) super.createDialogArea(parent);
            Composite container = new Composite(area, SWT.NONE);
            container.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
            container.setLayout(new GridLayout(2, false));

            createLabel(container, "Name:");
            nameText = createText(container);

            createLabel(container, "Color:");
            colorText = createText(container);

            createLabel(container, "Weight (grams):");
            weightText = createText(container);

            createLabel(container, "Height (cm):");
            heightText = createText(container);

            return area;
        }

        @Override
        protected void createButtonsForButtonBar(Composite parent) {
            okButton = createButton(parent, IDialogConstants.OK_ID, "Add Bird", true);
            createButton(parent, IDialogConstants.CANCEL_ID, IDialogConstants.CANCEL_LABEL, false);
        }

        @Override
        protected void okPressed() {
            String name      = nameText.getText().trim();
            String color     = colorText.getText().trim();
            String weightStr = weightText.getText().trim();
            String heightStr = heightText.getText().trim();

            if (name.isEmpty() || color.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
                MessageDialog.openError(getShell(), "Validation Error", "All fields are required!");
                return;
            }

            double weight, height;
            try {
                weight = Double.parseDouble(weightStr);
                height = Double.parseDouble(heightStr);
            } catch (NumberFormatException e) {
                MessageDialog.openError(getShell(), "Validation Error",
                        "Weight and height must be valid numbers!");
                return;
            }

            if (weight <= 0 || height <= 0) {
                MessageDialog.openError(getShell(), "Validation Error",
                        "Weight and height must be positive numbers!");
                return;
            }

            okButton.setEnabled(false);
            setMessage("Saving...");

            Bird bird = new Bird(name, color, weight, height);
            Shell shell = getShell();

            Job job = new Job("Adding bird...") {
                @Override
                protected IStatus run(IProgressMonitor monitor) {
                    try {
                        Bird created = BirdApiClient.getInstance().createBird(bird);
                        Display.getDefault().asyncExec(() -> {
                            if (!shell.isDisposed()) {
                                MessageDialog.openInformation(shell, "Success",
                                        "Bird '" + created.getName() + "' added successfully!");
                                setReturnCode(OK);
                                close();
                            }
                        });
                        return Status.OK_STATUS;
                    } catch (Exception e) {
                        Display.getDefault().asyncExec(() -> {
                            if (!shell.isDisposed()) {
                                MessageDialog.openError(shell, "Error",
                                        "Failed to add bird: " + e.getMessage());
                                okButton.setEnabled(true);
                                setMessage("Enter the bird's details");
                            }
                        });
                        return new Status(IStatus.ERROR, Activator.PLUGIN_ID,
                                "Failed to add bird: " + e.getMessage(), e);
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
