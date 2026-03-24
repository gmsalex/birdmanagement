package com.velocity.bird.eclipse.ui.handlers;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.handlers.HandlerUtil;

public class ShowAllSightingsHandler extends AbstractHandler {

    private static final String VIEW_ID = "com.velocity.bird.eclipse.ui.views.SightingListView";

    @Override
    public Object execute(ExecutionEvent event) throws ExecutionException {
        IWorkbenchWindow window = HandlerUtil.getActiveWorkbenchWindowChecked(event);
        IWorkbenchPage page = window.getActivePage();
        try {
            page.showView(VIEW_ID);
        } catch (PartInitException e) {
            throw new ExecutionException("Failed to open Sightings view", e);
        }
        return null;
    }
}
