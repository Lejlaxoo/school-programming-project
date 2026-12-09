import itumulator.world.Location;
import itumulator.world.World;

/**
 * Repræsenterer en lille kanin i verdenen.
 * 
 * En lille kanin kan bevæge sig rundt, spise græs, finde huller
 * og sove om natten. Når den bliver 3 år gammel, opgraderes den
 * til en {@link BigRabbit}.
 */
public class SmallRabbit extends Animal {

    /**
     * Returnerer den mængde kød, som kaninen giver, når den dør.
     *
     * @return 1, da en lille kanin giver 1 enhed kød.
     */
    @Override
    protected int getMeatAmount() {
        return 1; // En lille kanin giver 1 kød.
    }

    /**
     * Udfører kaninens handlinger i verdenen.
     *
     * Om dagen vågner kaninen, bevæger sig rundt og forsøger at spise
     * græs. Om natten forsøger den at finde et hul og sove i det.
     * Når kaninen når en alder på 3 år, bliver den erstattet af en
     * {@link BigRabbit}, hvor alder, energi og hulreference overføres.
     *
     * Kaninen dør, hvis dens energi når 0 eller mindre, eller hvis
     * den går tre dagture uden at finde mad.
     *
     * @param world den verden, som kaninen befinder sig i
     */
    @Override
    public void act(World world) {
        if (world.isDay()) {
            wakeUp(world);
        }

        if (!world.isOnTile(this)) {
            
            if(world.isNight()) {
                wasNight = true;
            }
            return;
        }

        if(!updateAge(world)) {
            return; 
        }

        if(age >= 3){
            Location rabbitLocation = world.getLocation(this);

            BigRabbit bigRabbit = new BigRabbit(age, energy);

            bigRabbit.wasNight = world.isNight(); // Overfører wasNight status til den nye BigRabbit og beholder stye på dag/nat ved overgnagen
            bigRabbit.hole = this.hole; // Overfører rabbitHole referencen til den nye BigRabbit, så den ikke laver flere huller på samme Tile.

            world.delete(this); // fjerne den lille kanin fra verdenen, da den nu bliver opgraderet til en stor kanin.

            world.setTile(rabbitLocation, bigRabbit); //  kaninen bliver til en BigRabbit, hvis den er 3 år gammel.
            return; // Afslutter metoden, da kaninen nu er blevet opgraderet.
        }
        
       if (world.isNight()) {
            getHole(world);
            moveTowardHole(world);
            sleepIfInHole(world);
        } else {
            moveRandomly(world);

            if (eatGrass(world)) {
                dayTurnsWithoutFood = 0; // Græs nulstiller tælleren
            } else {
                dayTurnsWithoutFood++; // Én dagtur uden mad
            }

            if (energy <= 0 || dayTurnsWithoutFood >= 3) {
                die(world);
                return;
            }
        }
        
        wasNight = world.isNight(); 
    }   
}

