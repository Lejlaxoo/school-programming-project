import itumulator.world.Location;
import itumulator.world.World;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Repræsenterer en ulv i verdenen.
 *
 * En ulv kan jage byttedyr, spise ådsler, kæmpe mod ulve fra andre flokke,
 * bevæge sig sammen med sin flok og opholde sig i flokkens fælles hule.
 * Voksne ulve kan desuden få unger, som bliver voksne efter at have spist
 * to måltider.
 */
public class Wolf extends Animal {
    private int turnsWithoutHunting = 0;
    private int mealsEaten = 0;
    private boolean isBaby;
    private final WolfPack pack;
    private final Random random = new Random();

    /**
     * Opretter en voksen ulv med sin egen ulveflok.
     */
    public Wolf() {
        this(new WolfPack(), false);
    }

    /**
     * Opretter en voksen ulv i den angivne flok.
     *
     * @param pack den flok, som ulven tilhører
     */
    public Wolf(WolfPack pack) {
        this(pack, false); //opretter en voksen ulv.
    }

    /**
     * Opretter en ulv i den angivne flok og bestemmer, om den er en unge.
     * Ulven tilføjes automatisk til flokken.
     *
     * @param pack den flok, som ulven tilhører
     * @param isBaby angiver, om ulven er en unge
     */
    public Wolf(WolfPack pack, boolean isBaby) {
        this.pack = pack;
        this.isBaby = isBaby;
        pack.addWolf(this); //tilføje baby ulven til flokken.
    }

    /**
     * Returnerer den mængde kød, som ulven giver, når den dør.
     *
     * @return 4 enheder kød
     */
    @Override
    protected int getMeatAmount() {
        return 4; 
    }

    /**
     * Udfører ulvens handlinger i verdenen.
     *
     * Ulven vågner om dagen, kan kæmpe mod rivaliserende ulve,
     * bygge en fælles hule, spise ådsler og jage. Den forsøger
     * også at holde sig tæt på sin flok og kan få unger ved hulen.
     * Hvis ulven går ti dagture uden at jage eller finde mad,
     * dør den.
     *
     * @param world den verden, som ulven befinder sig i
     */
    @Override
    public void act(World world) {
        if (!world.contains(this)) {
            return;
        }

        if (world.isDay()) {
            wakeUp(world); 
        }

        if (!world.isOnTile(this)) {
            return; // Ulven er stadig nede i hulen.
        }

        if (fightOverRabbit(world)) {
            return; // Vinderen har allerede spist kaninen.
        }

        fight(world); // vi ser om ulven møder en anden ulv fra en anden flok.

        if (!world.contains(this)) {
            return; // Ulven tabte kampen.
        }

        buildHole(world);

        if (enterDenAtNight(world)) {
            return; // stopper, hvis ulven er gået ned i hulen.
        }

        if (eatNearbyCarcass(world) || hunt(world)) {
            mealCount();
            return;
        }

        if (world.isDay()) {
            turnsWithoutHunting++;

            if (turnsWithoutHunting >= 10) {
                die(world);
                return;
            }
        }

        Hole den = pack.getDen(); // henter flokken fælles hule.

        if (den == null) {
            moveTowardsPack(world);
        } else if (world.isNight()) {
            moveCloserTo(world, world.getLocation(den));
            reproduceAtDen(world);
            enterDenAtNight(world);
        } else {
            reproduceAtDen(world);
            moveTowardsPack(world);
        }
    }

    /**
     * Forsøger at bygge en fælles hule til flokken.
     *
     * Hulen bygges kun, hvis flokken ikke allerede har en hule,
     * og mindst tre ulve fra samme flok befinder sig omkring
     * den aktuelle ulv. Hulen placeres på et tilfældigt ledigt
     * nabofelt.
     *
     * @param world den verden, som ulven befinder sig i
     */
    private void buildHole(World world) {
        if (pack.getDen() != null) {
            return; // Flokken har allerede en hule.
        }

        Location location = world.getLocation(this);
        int nearbyWolves = 1; // Tæl ulven selv med.

        for (Location neighbor : world.getSurroundingTiles(location)) {
            Object animal = world.getTile(neighbor);

            if (animal instanceof Wolf wolf && wolf != this && wolf.pack == pack) {
                nearbyWolves++;
            }
        }

        if (nearbyWolves < 3) {
            return; // Mindst to andre flokmedlemmer skal være ved siden af ulven.
        }

        List<Location> availableLocations = new ArrayList<>();

        for (Location neighbor : world.getEmptySurroundingTiles(location)) {
            if (!world.containsNonBlocking(neighbor)) {
                availableLocations.add(neighbor); // Der er plads til selve hulen.
            }
        }

        if (availableLocations.isEmpty()) {
            return;
        }

        Location denLocation = availableLocations.get(random.nextInt(availableLocations.size()));

        Hole den = new Hole();
        world.setTile(denLocation, den);
        pack.setDen(den);
    }

    /**
     * Forsøger at lade ulven gå ned i flokkens hule om natten.
     *
     * Ulven skal være inden for en afstand på ét felt fra hulen.
     * Når den går ned, gemmes hulereferencen, og ulven fjernes
     * midlertidigt fra verdenens synlige felter.
     *
     * @param world den verden, som ulven befinder sig i
     * @return true, hvis ulven går ned i hulen, ellers false
     */
    private boolean enterDenAtNight(World world) {
        Hole den = pack.getDen(); // hneter hulen.

        if (!world.isNight() || den == null) {
            return false; // ulven kan gp ned om natten, hvis hule findes.
        }

        Location wolfLocation = world.getLocation(this);
        Location denLocation = world.getLocation(den);

        if (distance(wolfLocation, denLocation) > 1) {
            return false; // Ulven er for langt væk til at gå ned.
        }

        this.hole = den;     // gemmer hulen, så wakeUp()ved hvor ulven skal komme op.
        world.remove(this); // Ulven går ned i hulen og lever stadig.
        return true;
    }

    /**
     * Forsøger at få en unge ved flokkens hule.
     *
     * Kun voksne ulve kan reproducere sig. Ulven skal være
     * inden for en afstand på ét felt fra hulen, og der er
     * 25 % chance for, at der bliver født en unge.
     * Ungen placeres på et tilfældigt ledigt nabofelt omkring hulen.
     *
     * @param world den verden, som ulven befinder sig i
     */
    private void reproduceAtDen(World world) {
        if (isBaby) {
            return; // Kun voksne ulve kan få unger.
        }

        Hole den = pack.getDen();

        if (den == null || !world.contains(den)) {
            return;
        }

        Location denLocation = world.getLocation(den);
        Location wolfLocation = world.getLocation(this);

        if (distance(wolfLocation, denLocation) > 1) {
            return;
        }

        if (rollForBaby() >= 25) {
            return; // 25 % chance for en unge.
        }

        List<Location> emptyLocations =
                new ArrayList<>(world.getEmptySurroundingTiles(denLocation));

        if (!emptyLocations.isEmpty()) {
            Location babyLocation = emptyLocations.get(random.nextInt(emptyLocations.size()));
            world.setTile(babyLocation, new Wolf(pack, true));
        }
    }
    

    /**
     * Flytter ulven i retning af det nærmeste levende flokmedlem.
     *
     * Hvis der ikke findes andre levende flokmedlemmer med
     * en placering i verdenen, bevæger ulven sig tilfældigt.
     *
     * @param world den verden, som ulven befinder sig i
     */
    private void moveTowardsPack(World world) {
        Location location = world.getLocation(this);
        Location nearestLocation = null;
        int nearestDistance = Integer.MAX_VALUE;// maksværdien fordi vi endnu ikke ved, hvor langt væk den nærmetse ulv er.

        for (Wolf member : pack.getWolves()) {
            if (member == this || !world.contains(member) || !world.isOnTile(member)) {
                continue; // Spring ulven selv og medlemmer uden placering over.
            }

            Location memberLocation = world.getLocation(member); //flokmedlemmet placering
            int memberDistance = distance(location, memberLocation); // afstand mellem de to ulve

            if (memberDistance < nearestDistance) {
                nearestDistance = memberDistance; // gemmer den korteste afstabd
                nearestLocation = memberLocation; // gemmer den nærmeste ulve placering
            }
        }

        if (nearestLocation == null) {
            moveRandomly(world);
        } else {
            moveCloserTo(world, nearestLocation);
        }
    }

    /**
     * Flytter ulven ét felt tættere på en bestemt position.
     *
     * Blandt de ledige nabofelter vælges et felt, der reducerer
     * afstanden til målet. Hvis flere felter er lige gode,
     * vælges et tilfældigt af dem.
     *
     * @param world den verden, som ulven befinder sig i
     * @param target den position, som ulven forsøger at nærme sig
     */
    private void moveCloserTo(World world, Location target) {
        Location location = world.getLocation(this);
        int currentDistance = distance(location, target);
        int bestDistance = currentDistance;
        List<Location> bestLocations = new ArrayList<>();

        for (Location neighbor : world.getEmptySurroundingTiles(location)) {
            
            int newDistance = distance(neighbor, target);

            if (newDistance < bestDistance) {
                bestDistance = newDistance;
                bestLocations.clear(); // fjerner tidligere bedste placeringer, da vi har fundet en bedre.
                bestLocations.add(neighbor);

            } else if (newDistance == bestDistance && newDistance < currentDistance) {
                bestLocations.add(neighbor);
            }
        }

        if (!bestLocations.isEmpty()) {
            Location nextLocation = bestLocations.get(random.nextInt(bestLocations.size()));
            world.move(this, nextLocation);
        }
    }

    /**
     * Beregner afstanden mellem to positioner.
     *
     * Afstanden beregnes som den største forskel mellem
     * positionernes x- og y-koordinater. Diagonale nabofelter
     * tæller derfor som én enhed.
     *
     * @param first den første position
     * @param second den anden position
     * @return afstanden mellem positionerne
     */
    private int distance(Location first, Location second) {
        int xDistance = Math.abs(first.getX() - second.getX());
        int yDistance = Math.abs(first.getY() - second.getY());
        return Math.max(xDistance, yDistance); // Et diagonalt nabofelt er ét skridt væk.
    }

    /**
     * Undersøger, om ulven møder en ulv fra en anden flok,
     * og gennemfører i så fald en kamp.
     *
     * Vinderen bestemmes af flokkenes størrelse. Den tabende
     * ulv dør.
     *
     * @param world den verden, som ulven befinder sig i
     */
    private void fight(World world) {
        Location location = world.getLocation(this);

        for (Location neighbor : world.getSurroundingTiles(location)) {
            Object animal = world.getTile(neighbor);

            if (animal instanceof Wolf rival && rival.pack != pack) {
               
                Wolf winner = chooseWinner(world, rival);

                if (winner == this) {
                    rival.die(world); // modstanderen dør, hvis denne ulv vinder kampen.
                } else {
                    die(world);
                }

                return;
            }
        }
    }

    /**
     * Undersøger, om ulven skal kæmpe mod en rivaliserende ulv
     * om en nærliggende kanin.
     *
     * Hvis en rivaliserende ulv findes ved kaninen, afgøres kampen.
     * Vinderen dræber kaninen, spiser det efterladte ådsel og
     * flytter til kaninens position.
     *
     * @param world den verden, som ulven befinder sig i
     * @return true, hvis en kamp om en kanin er blevet gennemført,
     *         ellers false
     */
    private boolean fightOverRabbit(World world) {
        Location location = world.getLocation(this);

        for (Location rabbitLocation : world.getSurroundingTiles(location)) {
            Object rabbit = world.getTile(rabbitLocation);

            if (!(rabbit instanceof SmallRabbit || rabbit instanceof BigRabbit)) {
                continue; // springer feltet ove, hvsi der er ikke en kanin.
            }

            for (Location neighbor : world.getSurroundingTiles(rabbitLocation)) {
                Object animal = world.getTile(neighbor);

                if (animal instanceof Wolf rival && rival.pack != pack) {
                    Wolf winner = chooseWinner(world, rival);

                    if (winner == this) {
                        rival.die(world);
                    } else {
                        die(world);
                    }

                    Animal prey = (Animal) rabbit; // bruger kanin som en animal, sp vi kan kalde die()
                    Carcass carcass = prey.die(world); // kanin dør og efterlader ådsel
                    winner.eatCarcass(world, carcass); 
                    world.move(winner, rabbitLocation);
                    winner.mealCount();
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Bestemmer vinderen af en kamp mellem to ulve fra forskellige flokke.
     *
     * Flokken med flest levende ulve vinder. Hvis flokkene er lige
     * store, vælges vinderen tilfældigt.
     *
     * @param world den verden, som ulvene befinder sig i
     * @param rival den rivaliserende ulv
     * @return den ulv, der vinder kampen
     */
    private Wolf chooseWinner(World world, Wolf rival) {
        int myPackSize = countLivingWolves(world); 
        int rivalPackSize = rival.countLivingWolves(world);

        if (myPackSize > rivalPackSize) {
            return this;
        }

        if (rivalPackSize > myPackSize) {
            return rival;
        }

        
        // vælger tilfældig vinder, hvis flokkene er lige store.
         if (random.nextBoolean()) {
            return this; // hvsi true, vinder ulv
        } else {
            return rival; // hvis false, vinder modstanderen.
        }
    }
    
    /**
     * Tæller antallet af levende ulve i denne ulvs flok.
     *
     * @param world den verden, som ulvene befinder sig i
     * @return antallet af levende ulve i flokken
     */
    private int countLivingWolves(World world) {
        int count = 0;

        for (Wolf wolf : pack.getWolves()) {
            if (world.contains(wolf)) {
                count++;
            }
        }

        return count;
    } 

    /**
     * Registrerer, at ulven har fået et måltid.
     *
     * Tælleren over dage uden jagt nulstilles. Hvis ulven er
     * en unge, øges dens måltidstæller. Efter to måltider
     * bliver ungen voksen.
     */
    private void mealCount() {
        turnsWithoutHunting = 0;

        if (isBaby) {
            mealsEaten++;

            if (mealsEaten >= 2) {
                isBaby = false; // En unge bliver voksen efter to måltider.
            }
        }
    } 

    /**
     * Undersøger, om ulven stadig er en unge.
     *
     * @return true, hvis ulven er en unge, ellers false
     */
    protected boolean isBaby() {
        return isBaby; 
    }

    /**
     * Trækker et tilfældigt tal, der bruges til at afgøre,
     * om ulven får en unge.
     *
     * @return et tilfældigt heltal mellem 0 og 99
     */
     int rollForBaby() {
        return random.nextInt(100); // Trækker et tal fra 0 til 99
    }
}