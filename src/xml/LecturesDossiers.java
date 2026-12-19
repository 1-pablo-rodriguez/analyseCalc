package xml;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.ParserConfigurationException;

import org.xml.sax.SAXException;

import calcul.enumerations.LocationFile;
import net.lingala.zip4j.core.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.FileHeader;

/**
 * Class permettant la lecture des différents fichiers remis par les étudiants.
 */
public class LecturesDossiers {

	
	private static EnsembleFichiers EC = new EnsembleFichiers();
	private record ContenuClasseur(String xml, boolean metaXmlPresent) {}
	private static final ContenuClasseur CLASSEUR_VIDE = new ContenuClasseur("", false);
	
	
	public LecturesDossiers( LocationFile location, String patch) throws ParserConfigurationException, SAXException, IOException {
		String NomDossier = null;
		String leNomDuRepertoire = patch;
		ContenuClasseur contenu = CLASSEUR_VIDE;
		String ContentObjectGraphicTableur = null;
		
		String fichierAnalyseods = null;

		
		File rep = new File(leNomDuRepertoire);
		
		if(location==LocationFile.DansDossier) {
			System.out.println();
			
			if(rep.isDirectory()) {
				File[] fichiers = rep.listFiles();
				
				for(int i=0; i<fichiers.length; i++ ) {
					if (fichiers[i].isDirectory() && "POINTSPLUS".equalsIgnoreCase(fichiers[i].getName())) continue;
					contenu = CLASSEUR_VIDE;
					ContentObjectGraphicTableur = "";
					fichierAnalyseods = null;
					NomDossier=null;
					
					if(fichiers[i].isDirectory()) {
						
						String filename = fichiers[i].getName();
						
						//String fichierAnalyseods = null ;
						if(fichiers[i].getName().contains("_")) {
							NomDossier = fichiers[i].getName().substring(0, fichiers[i].getName().indexOf("_"));
						}else {
							NomDossier = fichiers[i].getName();
						}
							
							File[] fichiers2 = fichiers[i].listFiles();
							for(int j=0; j<fichiers2.length; j++ ) {
								if(fichiers2[j].getName().contains(".")) {
									String ext = fichiers2[j].getName().substring( fichiers2[j].getName().lastIndexOf("."));
									if(ext.equals(".ods")) {
										contenu = ContenuContent(fichiers2[j]);
										fichierAnalyseods = fichiers2[j].getName();
										ContentObjectGraphicTableur	= ContenuContentObject(fichiers2[j]);
										}
								}
							}
							if(NomDossier==null) {NomDossier="inconnu"; filename="inconnu";}
							if(fichierAnalyseods==null) fichierAnalyseods="pas de fichier calc déposé.";

						
							if(fichierAnalyseods!=null) {
								new transformeXLMtoNode(fichierAnalyseods,false,null);
								node nod = transformeXLMtoNode.getNodeRoot();
								fichierAnalyseods = nod.ecritureXML().toString();
								
								if(ContentObjectGraphicTableur!=null) {
									// ContentObjectGraphicTableur="<Object num=\"0\" vide=\"true\"</Object>";
									new transformeXLMtoNode(ContentObjectGraphicTableur,false,null);
									nod = transformeXLMtoNode.getNodeRoot();
									ContentObjectGraphicTableur = nod.ecritureXML().toString();
								}
								
							}
							
							EC.AjouteEnsembleAnalyse(NomDossier, contenu.xml(), fichierAnalyseods, ContentObjectGraphicTableur, filename, contenu.metaXmlPresent());
							System.out.println(fichierAnalyseods);	
					}
				}

			}
		}
	
		
		if(location == LocationFile.UniquementFichier) {
			System.out.println();
			
			File[] fichiers = rep.listFiles();
			
			contenu = CLASSEUR_VIDE;
			fichierAnalyseods = null;
			NomDossier=null;

			for(int j=0; j<fichiers.length; j++ ) {
				if(fichiers[j].getName().contains(".")) {
					String ext = fichiers[j].getName().substring( fichiers[j].getName().lastIndexOf("."));
					if(fichiers[j].isFile()) {
						if(ext.equals(".ods")) { 
							contenu = ContenuContent(fichiers[j]);
							fichierAnalyseods = fichiers[j].getName();
							NomDossier=fichierAnalyseods;
							if(NomDossier.contains("_")) NomDossier = NomDossier.substring(0, NomDossier.indexOf("_"));
							ContentObjectGraphicTableur	= ContenuContentObject(fichiers[j]); fichierAnalyseods = fichiers[j].getName(); 								
							
							if(fichierAnalyseods!=null) {
								new transformeXLMtoNode(fichierAnalyseods,false,null);
								node nod = transformeXLMtoNode.getNodeRoot();
								
								fichierAnalyseods = nod.ecritureXML().toString();
								
								if(ContentObjectGraphicTableur!=null) {
									new transformeXLMtoNode(ContentObjectGraphicTableur,false,null);
									nod = transformeXLMtoNode.getNodeRoot();
									ContentObjectGraphicTableur = nod.ecritureXML().toString();
								}
								
							}
							
							
							EC.AjouteEnsembleAnalyse(NomDossier, contenu.xml(), fichierAnalyseods, ContentObjectGraphicTableur, "", contenu.metaXmlPresent());
							contenu = CLASSEUR_VIDE;
							ContentObjectGraphicTableur="";
							NomDossier="";
						}
					}
				}
				
			}
		}
		
		if(location == LocationFile.PourUnSeulFichier) {
			System.out.println();
			
			if(!rep.isFile()) return;
			
			contenu = CLASSEUR_VIDE;
			fichierAnalyseods = null;
			NomDossier=null;

				if(rep.getName().contains(".")) {
					String ext = rep.getName().substring( rep.getName().lastIndexOf("."));
						if(ext.equals(".ods")) { 
							contenu = ContenuContent(rep);
							fichierAnalyseods = rep.getName();
							NomDossier=fichierAnalyseods;
							if(NomDossier.contains("_")) NomDossier = NomDossier.substring(0, NomDossier.indexOf("_"));
							ContentObjectGraphicTableur	= ContenuContentObject(rep); fichierAnalyseods = rep.getName(); 								
							
							if(fichierAnalyseods!=null) {
								new transformeXLMtoNode(fichierAnalyseods,false,null);
								node nod = transformeXLMtoNode.getNodeRoot();
								
								fichierAnalyseods = nod.ecritureXML().toString();
								
								if(ContentObjectGraphicTableur!=null) {
									new transformeXLMtoNode(ContentObjectGraphicTableur,false,null);
									nod = transformeXLMtoNode.getNodeRoot();
									ContentObjectGraphicTableur = nod.ecritureXML().toString();
								}
								
							}
							
							
							EC.AjouteEnsembleAnalyse(NomDossier, contenu.xml(), fichierAnalyseods, ContentObjectGraphicTableur, "", contenu.metaXmlPresent());
							ContentObjectGraphicTableur="";
							NomDossier="";
						}
				}
				
		}
		
		
		
	}
	
	
	
	/**
	 * 
	 * @param Version
	 * @param patch
	 * @param fichierStudentInCurrentFolder
	 * @throws ParserConfigurationException
	 * @throws SAXException
	 * @throws IOException
	 */
	public LecturesDossiers(String pathFichier) throws ParserConfigurationException, SAXException, IOException {
		String NomDossier = null;
		
		ContenuClasseur contenu = CLASSEUR_VIDE;
		String ContentObjectGraphicTableur = null;
		String fichierAnalyseods = null;

		File fichiers = new File(pathFichier);
	
		ContentObjectGraphicTableur = "";
			
		String filename = fichiers.getName();
		if(fichiers.getName().contains(".")) {
			String ext = fichiers.getName().substring( fichiers.getName().lastIndexOf("."));
			filename = fichiers.getName();
			NomDossier = pathFichier;
			
			if(ext.equals(".ods")) {
				contenu = ContenuContent(fichiers);
				fichierAnalyseods = fichiers.getName();
				ContentObjectGraphicTableur	= ContenuContentObject(fichiers);
				fichierAnalyseods = fichiers.getName();
			}
		}
		
		if(fichierAnalyseods==null) fichierAnalyseods="pas de fichier calc déposé.";
		
		System.out.println("ContentT :" + contenu.xml());
		System.out.println("ContentObjectGraphicTableur :" + ContentObjectGraphicTableur);
		System.out.println("NomDossier :" + NomDossier);
		System.out.println("filename :" + filename);
		
		
		EC.AjouteEnsembleAnalyse(NomDossier, contenu.xml(), fichierAnalyseods, ContentObjectGraphicTableur, filename, contenu.metaXmlPresent());
	}
	
//	/**
//	 * 
//	 * @param zipf
//	 * @return
//	 * @throws ParserConfigurationException
//	 * @throws SAXException
//	 * @throws IOException
//	 */
//	private static String ContenuContent(File zipf) throws ParserConfigurationException, SAXException, IOException {
//		String content = null;
//		String style= null;
//		String meta =null;
//
//		try {
//            ZipFile zipFile = new ZipFile(zipf.getAbsolutePath());
//                      
//            @SuppressWarnings("unchecked")
//			List<FileHeader> fileHeaderList = (List<FileHeader>) zipFile.getFileHeaders();
//            
//            for (int i = 0; i < fileHeaderList.size(); i++) {
//            	FileHeader fileHeader = (FileHeader) fileHeaderList.get(i);
//            	net.lingala.zip4j.io.ZipInputStream is = zipFile.getInputStream(fileHeader);
//                
//            	if(fileHeader.getFileName().equals("content.xml")) {
//            		 int uncompressedSize = (int) fileHeader.getUncompressedSize();
//                     
//                     OutputStream os = new ByteArrayOutputStream(uncompressedSize);
//                     
//                     int bytesRead;
//                     
//                     byte[] buffer = new byte[4096];
//                     while ((bytesRead = is.read(buffer)) != -1) {
//                         os.write(buffer, 0, bytesRead);  // os le contenu du fichier
//                         }
//                     content = os.toString();
//                     
//            	}
//            	if(fileHeader.getFileName().equals("styles.xml")) {
//            		 int uncompressedSize = (int) fileHeader.getUncompressedSize();
//                     
//                     OutputStream os = new ByteArrayOutputStream(uncompressedSize);
//            		
//                     int bytesRead;
//
//                     byte[] buffer = new byte[4096];
//                    
//                     while ((bytesRead = is.read(buffer)) != -1) {
//                         os.write(buffer, 0, bytesRead);  // os le contenu du fichier
//                         }
//                     style = os.toString();
//            	}
//            	if(fileHeader.getFileName().equals("meta.xml")) {
//            		 int uncompressedSize = (int) fileHeader.getUncompressedSize();
//                     
//                     OutputStream os = new ByteArrayOutputStream(uncompressedSize);
//                     
//                     int bytesRead;
//
//                     byte[] buffer = new byte[4096];
//                    
//                     while ((bytesRead = is.read(buffer)) != -1) {
//                         os.write(buffer, 0, bytesRead);  // os le contenu du fichier
//                         }
//                     meta = os.toString();
//            	}
//            	
//            	
//            	
//            	
//            }
//        } catch (IOException ex) {
//            ex.printStackTrace(System.err);
//        } catch (net.lingala.zip4j.exception.ZipException e) {
//			e.printStackTrace();
//		}
//		
//		String tout = content + style + meta ;
//		
//		
//		 byte[] defaultBytes = tout.getBytes();
//         //Charset def = Charset.defaultCharset();
//         Charset utf8 = Charset.forName("utf-8");
//         ByteBuffer bb = ByteBuffer.wrap(defaultBytes);
//         CharBuffer cb = utf8.decode(bb);
//         tout = cb.toString();
//         
//
//         
//		return tout;
//	}
	
	
	@SuppressWarnings("unchecked")
	private static ContenuClasseur ContenuContent(File zipf) throws IOException {
	    StringBuilder tout = new StringBuilder(64_000);
	    boolean metaXmlPresent = false;

	    ZipFile zipFile;
		try {
			zipFile = new ZipFile(zipf);
		
		List<FileHeader> fileHeaderList;
		try {
			fileHeaderList = (List<FileHeader>) zipFile.getFileHeaders();


	    for (FileHeader fileHeader : fileHeaderList) {
	        String name = fileHeader.getFileName();
	        if ("meta.xml".equals(name)) metaXmlPresent = true;
	        if (!("content.xml".equals(name) || "styles.xml".equals(name) || "meta.xml".equals(name))) {
	            continue;
	        }

	        // On ferme bien le stream de chaque entrée
	        try (InputStream is = zipFile.getInputStream(fileHeader);
	             Reader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {

	            char[] buf = new char[8192];
	            int n;
	            while ((n = reader.read(buf)) != -1) {
	                tout.append(buf, 0, n);
	            }
	            tout.append('\n');
	        }
	    }
	    
		} catch (ZipException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		} catch (ZipException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} // OK: pas auto-closeable selon version zip4j

	    return new ContenuClasseur(tout.toString(), metaXmlPresent);
	}
	
	
	
	/**
	 * 
	 * @param zipf
	 * @return
	 * @throws ParserConfigurationException
	 * @throws SAXException
	 * @throws IOException
	 */
	private static String ContenuContentObject(File zipf) throws ParserConfigurationException, SAXException, IOException {
	String object= null;

	try {
        ZipFile zipFile = new ZipFile(zipf.getAbsolutePath());
                  
        @SuppressWarnings("unchecked")
		List<FileHeader> fileHeaderList = (List<FileHeader>) zipFile.getFileHeaders();
        
//        int CompteurObject = 1;
        
        for (int i = 0; i < fileHeaderList.size(); i++) {
        	FileHeader fileHeader = (FileHeader) fileHeaderList.get(i);
        	net.lingala.zip4j.io.ZipInputStream is = zipFile.getInputStream(fileHeader);
            
        	if(fileHeader.getFileName().contains("Object ") && fileHeader.getFileName().contains("/content.xml") ) {
        		String num = fileHeader.getFileName();
        		Pattern p = Pattern.compile("[a-zA-Z]");
        		Matcher m = p.matcher(num);
        		num = m.replaceAll("");
        		
        		p = Pattern.compile("/");
        		m = p.matcher(num);
        		num = m.replaceAll("");
        		
        		p = Pattern.compile(" ");
        		m = p.matcher(num);
        		num = m.replaceAll("");
        		
        		p = Pattern.compile("\\.");
        		m = p.matcher(num);
        		num = m.replaceAll("");
        		
        		int uncompressedSize = (int) fileHeader.getUncompressedSize();
                
                OutputStream os = new ByteArrayOutputStream(uncompressedSize);
       		
                int bytesRead;

                byte[] buffer = new byte[4096];
               
                while ((bytesRead = is.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);  // os le contenu du fichier
                    }
                object = "<Object num=\""+num+"\">" + os.toString() + "</Object>" + object;
        		
        	}
        	
 
        }
        
    } catch (IOException ex) {
        ex.printStackTrace(System.err);
    } catch (net.lingala.zip4j.exception.ZipException e) {
		e.printStackTrace();
	}
	
	
	String tout = object ;
	if(tout!=null) {
		 byte[] defaultBytes = tout.getBytes();
         //Charset def = Charset.defaultCharset();
         Charset utf8 = Charset.forName("utf-8");
         ByteBuffer bb = ByteBuffer.wrap(defaultBytes);
         CharBuffer cb = utf8.decode(bb);
         tout = cb.toString();
	}
	
     
	return tout;
}

	/**
	 * 
	 * @return
	 */
	public static EnsembleFichiers getEC() {
		return EC;
	}

	/**
	 * 
	 * @param eC
	 */
	public void setEC(EnsembleFichiers eC) {
		EC = eC;
	}

	

	
	
}
