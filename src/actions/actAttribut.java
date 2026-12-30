package actions;

import java.awt.event.ActionEvent;
import java.util.Set;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

import fenetres.attributs;
import fenetres.create;
import list.listeAttributsAnalyseCalc;
import xml.node;

public class actAttribut extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Evaluer les attributs du classeur" );
        putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/attributmini.png")) );
        putValue( Action.LARGE_ICON_KEY, new ImageIcon(create.class.getResource("/resources/attributmini.png")) );
        putValue( Action.SHORT_DESCRIPTION, "Évaluer les attributs du classeur au format OpenDocument (ODS)." );
    }
	@Override
	public void actionPerformed(ActionEvent e) {
		node nod = (node) fenetres.create.getSelectNode().getUserObject();
		
		int nbrAttribut = nod.getAttributs().size();
		
		Set<String> key = nod.getAttributs().keySet();
		for (String k : key) {		
			if(listeAttributsAnalyseCalc.isAttributAnalyseCalc(k)) {
				nbrAttribut--;
			}
		}
		
		
		
		if(nbrAttribut>0 || nod.getAttributs().containsKey(listeAttributsAnalyseCalc.SUIVI_ERREUR)) {
			if(nod.getLevel()>1 && !nod.getAllNameParents().contains("settings")) {
				new attributs(nod,fenetres.create.getTextNodeSelect());
			}else {
				JOptionPane.showMessageDialog(null, "Vous ne pouvez pas modifier directement les attributs de ce node." );
			}
		}else {
			JOptionPane.showMessageDialog(null, "Ce node ne contient pas d'attribut de Calc.");
		}		
	}

}
