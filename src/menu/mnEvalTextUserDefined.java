package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actEvalTextUserDefinedNon;
import actions.actEvalTextUserDefinedOui;
import fenetres.create;


public class mnEvalTextUserDefined {
	
	public static JMenu menu(){
		JMenu mnEvalTextUserDefined = new JMenu("Evaluer la valeur de la propriété");
		mnEvalTextUserDefined.setIcon(new ImageIcon(create.class.getResource("/resources/evaltextuserdefinedmini.png")));
		mnEvalTextUserDefined.add(new actEvalTextUserDefinedOui());
		mnEvalTextUserDefined.add(new actEvalTextUserDefinedNon());
		return mnEvalTextUserDefined;
	}

}
