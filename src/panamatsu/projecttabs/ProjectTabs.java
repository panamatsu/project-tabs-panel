package panamatsu.projecttabs;

import bitwig.obf.aBF; // an open project
import bitwig.obf.aBP; // a project tab, as the window header makes them
import bitwig.obf.aCB; // what a project tab needs from its window
import bitwig.obf.aBW; // a project's panel in a window
import bitwig.obf.aCp; // a project window
import bitwig.obf.aBl; // a window's dashboard
import bitwig.obf.aBg; // the dashboard's content
import bitwig.obf.dJV; // makes a list item's widget
import bitwig.obf.dSx; // a scroll view
import bitwig.obf.dnI; // a holder of one widget
import bitwig.obf.dyC; // a widget, as a holder takes it
import bitwig.obf.ruA; // what a size rule measures
import bitwig.obf.svm; // a size rule: max (Hnt), preferred, min
import bitwig.obf.dWo; // a list of widgets, one per item
import bitwig.obf.dve; // the base of all widgets
import bitwig.obf.dAa; // a button
import bitwig.obf.dWa; // a box child's stretch weight
import bitwig.obf.dWb; // a box: cfM(spacing, ...) horizontal, MRY(spacing, ...) vertical
import bitwig.obf.duY; // a label
import bitwig.obf.dnF; // a padding holder, with a frame and a background
import bitwig.obf.dqT; // an icon
import bitwig.obf.Sxr; // a fixed size rule
import com.bitwig.flt.prefs.pHE; // a recent project, as the preferences keep it
import bml.api.At;
import bml.api.Bml;
import bml.api.Hook;
import bml.panels.ViewContext;
import com.bitwig.base.geom.DoubleRectangle;
import com.bitwig.base.geom.IBe; // an axis: cfM horizontal, MRY vertical
import com.bitwig.base.geom.tfK; // a size: width, height
import com.bitwig.graphics.SYo; // a painter
import com.bitwig.flt.app.CHR; // the application

import java.util.HashSet;
import java.util.Set;

/**
 * The Projects view: Bitwig's own project tabs (aBP), one under another. The window header builds its tab strip the
 * same way in aCp.LEd(): a list (dWo) of aBP.cfM(project, window.mas()) over the application's open projects
 * (CHR.Grk().dvk()), in a scroll view. Each tab keeps everything it does in the header: click to switch, close, the
 * engine and unsaved marks, and switching to its project when something dragged hovers over it. The tabs fill the
 * top half of the panel; the bottom half holds New, Browse and the recent projects.
 */
public final class ProjectTabs {
    static final Bml.Mod MOD = Bml.mod("project-tabs-panel");
    private static final Set<String> SAID = new HashSet<>();
    private static int errors;

    private ProjectTabs() {
    }

    static void once(String what) {
        if (SAID.size() < 40 && SAID.add(what)) MOD.log(what);
    }

    static void error(String where, Throwable t) {
        if (errors++ < 10) MOD.log(where + " failed", t);
    }

    /** The view's content, for one window's panel. */
    static Object create(ViewContext context) {
        try {
            aBW panel = (aBW) context.window();
            aCp window = panel.uYs;
            dWo list = dWo.iAj(); // vertical
            list.cfM(new dJV() {
                @Override
                public dve createWidget(Object project) {
                    return WideTab.create((aBF) project, window.mas());
                }
            });
            list.ucQ(CHR.Grk().dvk());
            list.TMF(3); // spacing, as the header's strip
            once("projects list built");
            return Split.of(section(Fill.of(scroll(list))),
                    section(Fill.of(actions(window), duY.MIO("Recent"), scroll(recents()))));
        } catch (Throwable t) {
            error("building the projects list", t);
            return null;
        }
    }

    /** A vertical scroll view around a list. */
    static dSx scroll(dve content) {
        dSx scroll = dSx.MRY(content);
        scroll.iHb(true);
        scroll.eLY(false);
        return scroll;
    }

    /**
     * A section as Bitwig's inspector groups draw them (the mappings panel, bai.cfM(...)): a padding holder (dnF) with
     * the theme's group frame (q2u().Lcd()) and its darker background (PEn().Ai()).
     */
    static dve section(dve content) {
        dnF box = dnF.Hnt(content, 4);
        box.cfM(box.q2u().Lcd());
        box.UNj(box.PEn().Ai());
        return box;
    }

    /**
     * A vertical box that places its children itself (iK_, the layout pass) from its own size, which nothing caps.
     * Bitwig's boxes take their preferred height, and the panel holder (aYH's dWe) clamps its content to the content's
     * max height (iHb(axis): the size rule jI_()'s Hnt), so stretch weights left the recents in the middle. Here the
     * size rules (jH_ horizontal, jI_ vertical, never null) have no min and no max. A child is placed with
     * dve.cfM(position, size, axis) (IBe.cfM horizontal, IBe.MRY vertical), as Bitwig's own holders do (dJY.cfM);
     * fJR(axis) is a child's preferred size and eLY(long) turns design pixels into layout units.
     */
    abstract static class Free extends dWb {
        static final svm RULE = new svm() {
            @Override
            public long Hnt(ruA size) {
                return Long.MAX_VALUE;
            }

            @Override
            public long MRY(ruA size) {
                return 0L;
            }

            @Override
            public long cfM(ruA size) {
                return 0L;
            }
        };

        final dve[] children;

        Free(dve[] children) {
            this.children = children;
        }

        void init() {
            FzB(IBe.MRY); // vertical, as dWb.Hnt(IBe) makes one
            H_();
            for (dve child : children) HL(child);
        }

        @Override
        public tfK mL_() {
            return tfK.cfM(); // zero
        }

        @Override
        public tfK nj_() {
            return tfK.MRY(); // unbounded
        }

        @Override
        public svm jH_() {
            return RULE;
        }

        @Override
        public svm jI_() {
            return RULE;
        }

        @Override
        public void iK_() {
            try {
                layout(Sxo(), yiX());
            } catch (Throwable t) {
                error("laying out the panel", t);
            }
        }

        abstract void layout(long width, long height);

        void place(dve child, long y, long height) {
            child.cfM(0L, Sxo(), IBe.cfM);
            child.cfM(Math.max(0L, y), Math.max(0L, height), IBe.MRY);
        }
    }

    /** Children at their preferred heights, one under another; the last takes the rest. */
    static final class Fill extends Free {
        static Fill of(dve... children) {
            Fill box = new Fill(children);
            box.init();
            return box;
        }

        private Fill(dve[] children) {
            super(children);
        }

        @Override
        void layout(long width, long height) {
            long gap = eLY(4L), y = 0;
            for (int i = 0; i < children.length - 1; i++) {
                long h = children[i].fJR(IBe.MRY);
                place(children[i], y, h);
                y += h + gap;
            }
            place(children[children.length - 1], y, height - y);
        }
    }

    /** Two sections, one above the other, each half the height, with a gap between them. */
    static final class Split extends Free {
        static Split of(dve top, dve bottom) {
            Split box = new Split(new dve[] {top, bottom});
            box.init();
            return box;
        }

        private Split(dve[] children) {
            super(children);
        }

        @Override
        void layout(long width, long height) {
            long gap = eLY(8L), y = (height - gap) / 2;
            place(children[0], 0, y);
            place(children[1], y + gap, height - y - gap);
        }
    }

    /** New, as the dashboard's button (the window's command aCp.Zyp(), a runnable dmQ), and Browse (see browse). */
    static dve actions(aCp window) {
        dAa newProject = dAa.cfM("+ New", (Runnable) window.Zyp());
        dAa browse = dAa.cfM("Browse", (Runnable) () -> browse(window));
        dWa.cfM(newProject, 1f);
        dWa.cfM(browse, 1f);
        return dWb.cfM(4, new dve[] {newProject, browse});
    }

    /**
     * Bitwig's dashboard on its "My projects" page. The dashboard shows while the application's setting CHR.mlQ() is
     * on (aCp.VpW() toggles it); its top tab (Projects, Settings, Packages, Help) is shared, aBl.Lcd() picks Projects. Each window's dashboard is aCp.tSS (aBl), its content aBl.lYc (aBg). aBg's pages
     * are, by index: 0 recent (bhK wGc), 1 my projects (bhJ E3, "dashboard.my_projects"), 2 my templates, 3 quick
     * start; clicking "My projects" runs aBg.cfM(E3.MRY(), 1).
     */
    static void browse(aCp window) {
        try {
            aBl.Lcd(); // the dashboard's Projects tab, not the one last shown (Settings, Packages, Help)
            CHR.Grk().mlQ().setBoolValue(true);
            aBg dashboard = window.tSS.lYc; // the window's dashboard (aBl), its content (aBg)
            dashboard.cfM(dashboard.E3.MRY(), 1); // its "My projects" page
        } catch (Throwable t) {
            error("opening the dashboard's projects", t);
        }
    }

    /**
     * Recent projects: the preferences' observable list (CHR.hDc().bB(), the dashboard's source, of pHE), one button
     * each. A click opens it as the dashboard does (aBg.MRY(yC)): CHR.MRY(path, true) if the file is still there.
     */
    static dve recents() {
        dWo list = dWo.iAj();
        list.cfM(new dJV() {
            @Override
            public dve createWidget(Object item) {
                pHE recent = (pHE) item;
                // As the dashboard's rows (aBg.cfM(yC)): the project's icon, its name, a spring, and an Open button.
                dqT icon = dqT.cfM(recent.Ucl());
                icon.E3(0.5f);
                duY name = duY.MIO(recent.LaE());
                name.E3(0.5f);
                dAa open = dAa.cfM("Open", (Runnable) () -> {
                    try {
                        java.io.File file = recent.tp2().cfM();
                        if (file.exists()) CHR.Grk().MRY(file.getAbsolutePath(), true);
                    } catch (Throwable t) {
                        error("opening a recent project", t);
                    }
                });
                open.a_(new Sxr(100L));
                dWb row = dWb.IwV(3);
                row.HL(icon);
                row.Hnt(7L);
                row.HL(name);
                row.JJY();
                row.HL(open);
                return row;
            }
        });
        list.ucQ(CHR.Grk().hDc().bB());
        list.TMF(2);
        return list;
    }

    /**
     * A header tab that fills the panel's width. A vertical box gives each child the box's width clamped between the
     * child's min and max sizes. aBP caps its width twice: its sizes (iH_ preferred, mL_ min, nj_ max) are all the
     * preferred one, and so is its horizontal size rule (a_(Ixm), read back by jH_(); its Hnt is the max). Here both
     * maxima are unbounded (Long.MAX_VALUE, as tfK.MRY()); height and min stay. The tab's row ends in a spring before
     * the close button, so the button goes to the right edge.
     */
    static final class WideTab extends aBP {
        static WideTab create(aBF project, aCB window) {
            WideTab tab = new WideTab();
            tab.MRY(project, window);
            tab.H_();
            return tab;
        }

        @Override
        public tfK nj_() {
            return new tfK(Long.MAX_VALUE, iH_().IwV());
        }

        /**
         * The background, as a browser's vertical tab: a rounded button, filled brighter for the open project.
         * Replaces aBP.a_(SYo), which draws the header's underline (a 2 px "Subtler Light Text" bar at the bottom,
         * 30% for tabs not shown). Painter calls as there: cfM(long) scales, cfM(shape, radius) a rounded rect,
         * Hnt(colour), wGc() fills.
         */
        @Override
        public void a_(SYo g) {
            double inset = g.cfM(2L);
            DoubleRectangle box = new DoubleRectangle(inset, 0, Sxo() - 2 * inset, yiX());
            g.cfM(box, (double) g.cfM(4L));
            g.Hnt(Esj("Subtler Light Text").cfM(fFs() ? 0.22f : 0.07f));
            g.wGc();
        }

        @Override
        public svm jH_() {
            svm rule = super.jH_();
            return rule == null ? null : new svm() {
                @Override
                public long Hnt(ruA size) {
                    return Long.MAX_VALUE;
                }

                @Override
                public long MRY(ruA size) {
                    return rule.MRY(size);
                }

                @Override
                public long cfM(ruA size) {
                    return rule.cfM(size);
                }
            };
        }
    }

    /**
     * The window header's tab strip is left empty: aCp.H_() puts the strip's list (aCp.LEd()) into its holder
     * (aCp.Guv, a dnI) with dnI.cfM(dyC); that call is skipped, so the holder has nothing to show and takes no width.
     * Hiding the holder doesn't last: Bitwig binds its visibility to its own setting. With the strip gone, the header's
     * three slots fit on one line again (with it, a toolbar in the header's middle slot drops to a second line).
     */
    @Hook(id = "header-tabs-empty", target = aCp.class, method = "H_()V", at = At.REPLACE_CALL,
            callOwner = dnI.class, call = "cfM(LdyC;)V", occurrence = 1)
    public static void headerTabsEmpty(dnI holder, dyC strip) {
        once("header tab strip left out");
    }
}
