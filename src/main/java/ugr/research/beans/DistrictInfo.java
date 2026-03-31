package ugr.research.beans;

/**
 * 
 * This class stores the information of the districts.
 * 
 * @author jfrobles
 * @date 2025/11/21
 * @place Granada
 * 
 */
public class DistrictInfo {
    private String[] names;
    private int[] ids;
    private int[][] matrix;

    /**
     * Returns the number of districts.
     * 
     * @return the number of districts
     */
    public int getNrDistricts() {
        return names.length;
    }
    /**
     * Returns the names of the districts.
     * 
     * @return the names of the districts
     */
    public String[] getNames() {
        return names;
    }

    /**
     * Returns the ids of the districts.
     * 
     * @return the ids of the districts
     */
    public int[] getIds() {
        return ids;
    }

    /**
     * Returns the matrix of the districts.
     * 
     * @return the matrix of the districts
     */
    public int[][] getMatrix() {
        return matrix;
    }
    
    /**
     * Returns the name of the district by id.
     * 
     * @param id the id of the district
     * @return the name of the district
     */
    public String getNameById(int id) {
        return names[id];
    }
}
