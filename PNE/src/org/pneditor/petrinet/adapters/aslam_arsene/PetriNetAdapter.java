package org.pneditor.petrinet.adapters.aslam_arsene;

import org.pneditor.petrinet.AbstractArc;
import org.pneditor.petrinet.AbstractNode;
import org.pneditor.petrinet.AbstractPlace;
import org.pneditor.petrinet.AbstractTransition;
import org.pneditor.petrinet.PetriNetInterface;
import org.pneditor.petrinet.UnimplementedCaseException;

import petri.Arc;
import petri.ArcEntrant;
import petri.ArcSortant;
import petri.ArcVideur;
import petri.ArcZero;
import petri.Place;
import petri.ReseauPetri;
import petri.Transition;

/**
 * Adaptateur (patron Adapter) : PNE manipule une {@link PetriNetInterface},
 * chaque appel doit être traduit vers notre ReseauPetri.
 * PNE charge cette classe par son nom : elle doit s'appeler PetriNetAdapter
 * et avoir un constructeur sans argument.
 */
public class PetriNetAdapter extends PetriNetInterface {

    private final ReseauPetri reseau = new ReseauPetri();

    @Override
    public AbstractPlace addPlace() {
        Place place = new Place("P", 0);
        reseau.addPlace(place);
        return new PlaceAdapter(place);
    }

    @Override
    public AbstractTransition addTransition() {
        Transition transition = new Transition("T");
        reseau.addTransition(transition);
        return new TransitionAdapter(transition);
    }

    @Override
    public AbstractArc addRegularArc(AbstractNode source, AbstractNode destination)
            throws UnimplementedCaseException {
        Arc arc;
        if (source instanceof PlaceAdapter && destination instanceof TransitionAdapter) {
            Place place = ((PlaceAdapter) source).getPlace();
            Transition transition = ((TransitionAdapter) destination).getTransition();
            arc = new ArcEntrant(place, transition, 1);
        } else if (source instanceof TransitionAdapter && destination instanceof PlaceAdapter) {
            Transition transition = ((TransitionAdapter) source).getTransition();
            Place place = ((PlaceAdapter) destination).getPlace();
            arc = new ArcSortant(place, transition, 1);
        } else {
            throw new UnimplementedCaseException("Un arc régulier doit relier une place et une transition.");
        }

        return registerArc(arc, source, destination);
    }

    private AbstractArc registerArc(Arc arc, AbstractNode source, AbstractNode destination)
            throws UnimplementedCaseException {
        if (!reseau.getPlaces().contains(arc.getPlace())
                || !reseau.getTransitions().contains(arc.getTransition())) {
            throw new UnimplementedCaseException("Les deux extrémités doivent appartenir à ce réseau.");
        }

        try {
            reseau.addArc(arc);
        } catch (IllegalArgumentException e) {
            throw new UnimplementedCaseException(e.getMessage());
        }
        return new ArcAdapter(arc, source, destination, ArcAdapter.Type.REGULAR);
    }

    @Override
    public AbstractArc addInhibitoryArc(AbstractPlace place, AbstractTransition transition)
            throws UnimplementedCaseException {
        if (!(place instanceof PlaceAdapter) || !(transition instanceof TransitionAdapter)) {
            throw new UnimplementedCaseException("Un arc inhibiteur doit relier une place à une transition du modèle.");
        }

        Place modelPlace = ((PlaceAdapter) place).getPlace();
        Transition modelTransition = ((TransitionAdapter) transition).getTransition();
        return registerArc(new ArcZero(modelPlace, modelTransition), place, transition);
    }

    @Override
    public AbstractArc addResetArc(AbstractPlace place, AbstractTransition transition)
            throws UnimplementedCaseException {
        if (!(place instanceof PlaceAdapter) || !(transition instanceof TransitionAdapter)) {
            throw new UnimplementedCaseException("Un arc reset doit relier une place à une transition du modèle.");
        }

        Place modelPlace = ((PlaceAdapter) place).getPlace();
        Transition modelTransition = ((TransitionAdapter) transition).getTransition();
        return registerArc(new ArcVideur(modelPlace, modelTransition), place, transition);
    }

    @Override
    public void removePlace(AbstractPlace place) {
        reseau.removePlace(((PlaceAdapter) place).getPlace());
    }

    @Override
    public void removeTransition(AbstractTransition transition) {
        reseau.removeTransition(((TransitionAdapter) transition).getTransition());
    }

    @Override
    public void removeArc(AbstractArc arc) {
        reseau.removeArc(((ArcAdapter) arc).getArc());
    }

    @Override
    public boolean isEnabled(AbstractTransition transition) {
        return ((TransitionAdapter) transition).getTransition().isFireable();
    }

    @Override
    public void fire(AbstractTransition transition) {
        Transition modelTransition = ((TransitionAdapter) transition).getTransition();
        reseau.step(modelTransition);
    }
}
