import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import java.awt.Color;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Indeholder programmets startpunkt og oprettelsen af simulationen.
 *
 * Klassen indlæser en inputfil med information om verdenens størrelse
 * og antallet af forskellige aktører og objekter.
 * Ud fra inputfilen oprettes verdenen, hvorefter græs, dyr, buske,
 * huller, ådsler og svampe placeres på tilfældige eller specificerede
 * positioner.
 *
 * Klassen sørger også for at tildele de forskellige objekter
 * deres visuelle repræsentation i simulationen.
 */
public class Main {
    
    /**
     * Starter programmet og opretter simulationen.
     *
     * Først indlæses information fra inputfilen, herunder
     * verdenens størrelse og antallet af de forskellige objekter.
     * Derefter oprettes verdenen, og de forskellige aktører og
     * objekter placeres på kortet.
     *
     * Hvis inputfilen ikke kan findes, udskrives en fejlmeddelelse,
     * og programmet afsluttes.
     *
     * @param args Kommandolinjeargumenter. Anvendes ikke i programmet.
     * @throws FileNotFoundException Hvis inputfilen ikke kan findes.
     */
    public static void main(String[] args) throws FileNotFoundException {
        int size;
        int grassCount = 0;
        int burrowCount =0; 
        int rabbitCount = 0;
        List<Integer> wolfPackSizes = new ArrayList<>();
        List<Location> bearLocations = new ArrayList<>();
        int normalBushCount = 0;
        int berryBushCount = 0;
        int carcassCount = 0;
        int carcassWithFungiCount = 0;

        Random random = new Random(); 
        try (Scanner scanner = new Scanner(new File("Data/demo-heleVerden.txt"))) {
            size = scanner.nextInt();
            scanner.nextLine();

            while (scanner.hasNext()) {
                String type = scanner.next();   // fx "grass", "burrow" eller "rabbit"
                String range = scanner.next();  // fx "3-5" eller "4"
                
                boolean hasFungi = type.equals("carcass") && range.equals("fungi");
                if (hasFungi) {
                    range = scanner.next();
                }

                int count;
                if (range.contains("-")) {
                    count = getRandomCount(range, random);
                } else {
                    count = Integer.parseInt(range);
                }

                if (type.equals("grass")) {
                    grassCount = count;
                } else if (type.equals("burrow")) {
                    burrowCount = count;
                } else if (type.equals("rabbit")) {
                    rabbitCount = count;
                } else if (type.equals("wolf")) {
                    wolfPackSizes.add(count);
                }  else if (type.equals("bear")) {

                    String coordinates = "";
                    
                    if(scanner.hasNextLine()) {
                        coordinates = scanner.nextLine();
                    }

                    if (coordinates.indexOf('(') != -1 && coordinates.indexOf(',') != -1 &&
                    coordinates.indexOf(')') != -1) { // tjekker om teksten indeholder ( komma og )
                    // indexof finder indekst af disse teg og retnuere -1, hvis tegnet ikke findes. 

                    String xText = coordinates.substring( // xkoordinatet udtrykkes om tekst
                        coordinates.indexOf('(') + 1, // starter lige fter ()
                        coordinates.indexOf(',') // stopper inden kommaet
                    );

                        String yText = coordinates.substring(
                            coordinates.indexOf(',') + 1,
                            coordinates.indexOf(')')
                        );

                        int x = Integer.parseInt(xText); //omdanner x fra tkst til heltal
                        int y = Integer.parseInt(yText);

                        Location bearLocation = new Location(x, y); // oprette placering og genne det i listen
                        bearLocations.add(bearLocation);

                    } else {

                        for (int i = 0; i < count; i++) {
                            bearLocations.add(null); // bjørne har endu ikke fået tildelt en placering, så vi tilføjer null til listen.
                        }
                }

                } else if (type.equals("normalBush")) {
                    normalBushCount = count;
                } else if (type.equals("berry")) {
                    berryBushCount = count;
                } else if (type.equals("carcass")) {
                    if (hasFungi) {
                        carcassWithFungiCount += count;
                    } else {
                        carcassCount += count;
                    }
                }
            }

        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + e.getMessage());
            return; 
        }

        Program p = new Program( size, 800, 75);

        World w = p.getWorld();  

        for (int i = 0; i < grassCount; i++) {
            int x = random.nextInt(size);
            int y = random.nextInt(size); 
            Location randomLocation = new Location(x, y);

            while (w.containsNonBlocking(randomLocation)) {
                x = random.nextInt(size);
                y = random.nextInt(size);
                randomLocation = new Location(x, y);
            }

            w.setTile(randomLocation, new Grass()); // Placerer græs på et tilfældigt tile i verdenen

        }
        p.setDisplayInformation( Grass.class, new DisplayInformation(new Color(1, 142, 66), "grass")); 

        for (Location bearLocation : bearLocations) {
            if (bearLocation != null && w.isTileEmpty(bearLocation)) {
                w.setTile(bearLocation, new Bear()); // Placér bjørnen på dens faste felt.
            }
        }

        for (int i = 0; i < rabbitCount; i++) {
            int x = random.nextInt(size);
            int y = random.nextInt(size); 

            Location randomLocation = new Location(x, y);

            while (!w.isTileEmpty(randomLocation)) {
                x = random.nextInt(size);
                y = random.nextInt(size);
                randomLocation = new Location(x, y);
            }
            SmallRabbit rabbit = new SmallRabbit();
            w.setTile(randomLocation, rabbit); 

        }
        p.setDisplayInformation(BigRabbit.class, new DisplayInformation(Color.WHITE, "rabbit-large")); 
        p.setDisplayInformation(SmallRabbit.class, new DisplayInformation(Color.WHITE, "rabbit-small"));

        for (int i = 0; i < burrowCount; i++) {
            int x = random.nextInt(size);
            int y = random.nextInt(size);
            Location randomLocation = new Location(x, y);

            while (!w.isTileEmpty(randomLocation) || w.containsNonBlocking(randomLocation)) {
                x = random.nextInt(size);
                y = random.nextInt(size);
                randomLocation = new Location(x, y);
            }
            holeDigging(w, randomLocation);

        }
        p.setDisplayInformation(Hole.class, new DisplayInformation(Color.magenta, "hole-small"));
        

        for (int packSize : wolfPackSizes) {
        WolfPack pack = new WolfPack(); // Opretter én ny flok for denne inputlinje.
      
            for (int i = 0; i < packSize; i++) {
                int x = random.nextInt(size);
                int y = random.nextInt(size);

                Location randomLocation = new Location(x, y);

            while (!w.isTileEmpty(randomLocation) || w.containsNonBlocking(randomLocation)) { // Finder et ledigt felt.
                x = random.nextInt(size);
                y = random.nextInt(size);

                randomLocation = new Location(x, y);
            }

            Wolf wolf = new Wolf(pack); // Opretter ulven i den fælles flok.

            w.setTile(randomLocation, wolf); // Placerer ulven i verden.
            }
        }
        p.setDisplayInformation( Wolf.class, new DisplayInformation(Color.BLACK, "wolf"));
        p.setDisplayInformation( Hole.class, new DisplayInformation(Color.BLACK, "hole"));
        
        for (Location bearLocation : bearLocations) {

            if (bearLocation == null) {

                int x = random.nextInt(size);
                int y = random.nextInt(size);

                Location randomLocation = new Location(x, y);

                while (!w.isTileEmpty(randomLocation) || w.containsNonBlocking(randomLocation)) {
                    x = random.nextInt(size);
                    y = random.nextInt(size);

                    randomLocation = new Location(x, y);
                }

                w.setTile(randomLocation, new Bear());

            } 
        }
        
        p.setDisplayInformation(Bear.class, new DisplayInformation(Color.WHITE, "bear"));


        for (int i = 0; i < normalBushCount; i++) {
            int x = random.nextInt(size);
            int y = random.nextInt(size);

            Location randomLocation = new Location(x, y);

            while (!w.isTileEmpty(randomLocation) || w.containsNonBlocking(randomLocation)) {
                x = random.nextInt(size);
                y = random.nextInt(size);
                randomLocation = new Location(x, y);
            }

            w.setTile(randomLocation, new NormalBush());
        }
        
        for (int i = 0; i < berryBushCount; i++) {
            int x = random.nextInt(size);
            int y = random.nextInt(size);

            Location randomLocation = new Location(x, y);

            while (!w.isTileEmpty(randomLocation) || w.containsNonBlocking(randomLocation)) {
                x = random.nextInt(size);
                y = random.nextInt(size);
                randomLocation = new Location(x, y);
            }

            w.setTile(randomLocation, new BerryBush());
        }
           
        for (int i = 0; i < carcassCount + carcassWithFungiCount; i++) {
            int x = random.nextInt(size);
            int y = random.nextInt(size); 
            Location randomLocation = new Location(x, y);

            while (!w.isTileEmpty(randomLocation)||w.containsNonBlocking(randomLocation)) {
                x = random.nextInt(size);
                y = random.nextInt(size);
                randomLocation = new Location(x, y);
            }
            Carcass carcass = new Carcass();
            if (i >= carcassCount) {
                carcass.setFungi(new Fungi(carcass.getMeat()));
            }
            w.setTile(randomLocation, carcass); // Placerer carcass på et tilfældigt tile i verdenen

        }
        p.setDisplayInformation( Carcass.class, new DisplayInformation(Color.BLUE, "carcass"));
        p.setDisplayInformation(Fungi.class, new DisplayInformation(Color.WHITE, "fungi"));

        p.show();

    }
        

    /**
     * Udregner et tilfældigt heltal inden for et angivet interval.
     *
     * Intervallet angives som en tekststreng med formatet
     * "min-max". Både minimum- og maksimumværdien er inkluderet
     * i det mulige resultat.
     *
     * @param range Intervallet angivet som en tekststreng,
     *              eksempelvis "3-5".
     * @param random Random-objekt, der bruges til at generere
     *               det tilfældige tal.
     * @return Et tilfældigt heltal mellem intervallets minimum
     *         og maksimum, inklusive begge værdier.
     */
    private static int getRandomCount(String range, Random random) {
        String[] parts = range.split("-"); // deleter fx 6-8 i 6 og 8, så vi kan bruge dem som min og max
        int min = Integer.parseInt(parts[0]); // laver vi 6 og 8 om til int fordi de var strings før
        int max = Integer.parseInt(parts[1]);
        return random.nextInt(max - min + 1) + min; // Fx 6-8: vælger 0, 1 eller 2 og lægger 6 til, så resultatet bliver 6, 7 eller 8
    }

    /**
     * Opretter et hul på en bestemt position i verdenen.
     * Hullet placeres på det angivne felt og tilføjes samtidig
     * til Animal-klassens fælles liste over huller, så dyrene
     * kan finde og benytte det.
     *
     * @param world Den verden, som hullet skal placeres i.
     * @param place Positionen, hvor hullet skal oprettes.
     */
    private static void holeDigging(World world, Location place) { // kaninen hul der allerede ligger på kortet når stimulation begynder og kan kaniner bruger det her hul til fx sove
        Hole hole = new Hole();
        world.setTile(place, hole);
        Animal.addHole(hole);
    } 

}


