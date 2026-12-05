package actions;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;

import fenetres.create;
import fenetres.filechooserXML;
import xml.node;

public class actOpen extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Ouvrir un fichier d'analyse" );
        putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/fichierAnalysemini.png")) );
        putValue( Action.MNEMONIC_KEY, KeyEvent.VK_O );
        putValue( Action.SHORT_DESCRIPTION, "Ouvrir un nouveau fichier d'analyse (CTRL+O)" );
        putValue( Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK) ); 
    }
	@Override
	public void actionPerformed(ActionEvent e) {
       	new filechooserXML();
       	if(calc.commandes.fichierAnalyseValide) {
       		try {
				calc.commandes.sujetSauvegarde = calc.commandes.sujet.clone();
			} catch (CloneNotSupportedException e1) {
				JOptionPane.showMessageDialog(null, e1.toString(), "Erreur", JOptionPane.ERROR_MESSAGE);
				e1.printStackTrace();
			}
       		fenetres.create.constructionTree();
      		fenetres.create.getTextNodeSelect().afficheChargementFichierAnalyse();
       	}else {
       		fenetres.create.getTextNodeSelect().setContentType("text/html");
       		fenetres.create.getTextNodeSelect().setText("<h1>Ce fichier n'est pas valide.</h1>");
			calc.commandes.sujet = new node();
       	}	
	}

}
