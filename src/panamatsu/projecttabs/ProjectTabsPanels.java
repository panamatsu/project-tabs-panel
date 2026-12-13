package panamatsu.projecttabs;

import bml.panels.PanelProvider;
import bml.panels.Panels;

/** Registers the Projects view on the browser side. */
public final class ProjectTabsPanels implements PanelProvider {
    @Override
    public void declare(Panels panels) {
        panels.view("projects", "Projects")
              .icon("projects_icon")
              .content(ProjectTabs::create)
              .side("browser")
              .scale(false);
    }
}
