package actions;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

import fenetres.create;
import xml.node;
import xml.transformeXLMtoNode;

public class actPaste extends AbstractAction {

    private static final long serialVersionUID = 1L;

    {
        putValue(Action.NAME, "Coller");
        putValue(Action.SMALL_ICON, new ImageIcon(getClass().getResource("/resources/paste.png")));
        putValue(Action.SHORT_DESCRIPTION, "Coller (CTRL+V)");
        putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_V, KeyEvent.CTRL_DOWN_MASK));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (create.getSelectNode() == null) return;

        try {
            if (collerNoeud(Toolkit.getDefaultToolkit().getSystemClipboard())) return;
        } catch (IllegalStateException erreur) {
            JOptionPane.showMessageDialog(create.getTree(), "Le presse-papiers est indisponible.",
                    "Coller", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (UnsupportedFlavorException | IOException erreur) {
            // Le presse-papiers ne contient pas de nœud lisible.
        }
        JOptionPane.showMessageDialog(create.getTree(), "Le presse-papiers doit contenir le XML d’un seul nœud.",
                "Coller", JOptionPane.WARNING_MESSAGE);
    }

    static boolean collerNoeud(Clipboard pressePapier) throws UnsupportedFlavorException, IOException {
        var arbre = create.getTree();
        if (!(arbre.getLastSelectedPathComponent() instanceof DefaultMutableTreeNode selection)
                || !(selection.getUserObject() instanceof node parent)
                || !(arbre.getModel() instanceof DefaultTreeModel modele)
                || !pressePapier.isDataFlavorAvailable(DataFlavor.stringFlavor)) return false;
        String xml = (String) pressePapier.getData(DataFlavor.stringFlavor);
        new transformeXLMtoNode(xml, false, null);
        node racine = transformeXLMtoNode.getNodeRoot();
        if (racine.getNbrEnfants() != 1 || racine.getContenu().stream().anyMatch(texte -> !texte.isBlank())) return false;

        node copie = racine.retourneFirstEnfant();
        if (!noeudComplet(copie)) return false;

        DefaultMutableTreeNode branche = construireBranche(copie);
        parent.addEnfant(copie);
        copie.recalculLevel();
        modele.insertNodeInto(branche, selection, selection.getChildCount());
        arbre.expandPath(new TreePath(selection.getPath()));
        return true;
    }

    private static DefaultMutableTreeNode construireBranche(node noeud) {
        DefaultMutableTreeNode branche = new DefaultMutableTreeNode(noeud);
        for (node enfant : noeud.getEnfants()) {
            if (!"settings".equals(enfant.getNameNode())) {
                branche.add(construireBranche(enfant));
            }
        }
        return branche;
    }

    private static boolean noeudComplet(node noeud) {
        return noeud.isNodeClose() && noeud.getEnfants().stream().allMatch(actPaste::noeudComplet);
    }
}
