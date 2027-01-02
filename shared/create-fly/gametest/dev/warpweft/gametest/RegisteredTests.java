package dev.warpweft.gametest;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import dev.warpweft.WarpWeft;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** Hands {@link LoomTests} to the game. In this version that only works with a method for each of them. */
public class RegisteredTests {

	private static final String ROOM = WarpWeft.ID + ":empty";

	/** Fails if someone adds a test to {@link LoomTests} but not to this list. */
	@GameTest(structure = ROOM, maxTicks = 100)
	public void noTestIsMissing(GameTestHelper helper) {
		Set<String> here = Arrays.stream(RegisteredTests.class.getDeclaredMethods())
			.filter(method -> method.isAnnotationPresent(GameTest.class))
			.map(method -> method.getName())
			.collect(Collectors.toSet());
		Arrays.stream(LoomTests.class.getDeclaredMethods())
			.filter(method -> method.isAnnotationPresent(RoomTest.class))
			.forEach(method -> TestRoom.check(here.contains(method.getName()), "Add " + method.getName() + " here"));
		helper.succeed();
	}

	@GameTest(structure = ROOM, maxTicks = 140)
	public void weavesThePunchedPicture(GameTestHelper helper) {
		LoomTests.weavesThePunchedPicture(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 200)
	public void oneRowPerRotation(GameTestHelper helper) {
		LoomTests.oneRowPerRotation(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 140)
	public void weavesStripesWithoutAHead(GameTestHelper helper) {
		LoomTests.weavesStripesWithoutAHead(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 260)
	public void shortChainsRepeatAndEqualClothsStack(GameTestHelper helper) {
		LoomTests.shortChainsRepeatAndEqualClothsStack(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 260)
	public void waitsForThreadAndGoesOn(GameTestHelper helper) {
		LoomTests.waitsForThreadAndGoesOn(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 320)
	public void keepsTheClothWhileTheOutputIsFull(GameTestHelper helper) {
		LoomTests.keepsTheClothWhileTheOutputIsFull(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 140)
	public void remembersAHalfFinishedCloth(GameTestHelper helper) {
		LoomTests.remembersAHalfFinishedCloth(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 200)
	public void hoppersBringThreadAndTakeCloth(GameTestHelper helper) {
		LoomTests.hoppersBringThreadAndTakeCloth(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 200)
	public void funnelsBringThreadAndTakeCloth(GameTestHelper helper) {
		LoomTests.funnelsBringThreadAndTakeCloth(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void playersLoadThreadAndTurnTheLoom(GameTestHelper helper) {
		LoomTests.playersLoadThreadAndTurnTheLoom(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void playersSwapCards(GameTestHelper helper) {
		LoomTests.playersSwapCards(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void punchingOnlyChangesCardsInTheHand(GameTestHelper helper) {
		LoomTests.punchingOnlyChangesCardsInTheHand(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void hangingClothKeepsItsPattern(GameTestHelper helper) {
		LoomTests.hangingClothKeepsItsPattern(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void brokenBlocksDropWhatIsInside(GameTestHelper helper) {
		LoomTests.brokenBlocksDropWhatIsInside(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void theHeadFacesTheSameWayAsTheLoom(GameTestHelper helper) {
		LoomTests.theHeadFacesTheSameWayAsTheLoom(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void everythingHasARecipeAndDropsItself(GameTestHelper helper) {
		LoomTests.everythingHasARecipeAndDropsItself(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 200)
	public void everyWarpThreadCanHaveItsOwnColor(GameTestHelper helper) {
		LoomTests.everyWarpThreadCanHaveItsOwnColor(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void loomsFromTheFirstVersionKeepWhatIsInside(GameTestHelper helper) {
		LoomTests.loomsFromTheFirstVersionKeepWhatIsInside(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void oneColorLeavesRoomForTheOthers(GameTestHelper helper) {
		LoomTests.oneColorLeavesRoomForTheOthers(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void cardsInTheOtherHandCanBeCopied(GameTestHelper helper) {
		LoomTests.cardsInTheOtherHandCanBeCopied(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void schematicsKeepThePictureOfCloth(GameTestHelper helper) {
		LoomTests.schematicsKeepThePictureOfCloth(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void schematicsKeepTheColorsOfTheLoom(GameTestHelper helper) {
		LoomTests.schematicsKeepTheColorsOfTheLoom(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void clipboardsCopyTheColorsOfTheLoom(GameTestHelper helper) {
		LoomTests.clipboardsCopyTheColorsOfTheLoom(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 140)
	public void gogglesShowWhichCardIsNext(GameTestHelper helper) {
		LoomTests.gogglesShowWhichCardIsNext(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 300)
	public void holesBecomeRedstone(GameTestHelper helper) {
		LoomTests.holesBecomeRedstone(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 300)
	public void oneCardPerRotation(GameTestHelper helper) {
		LoomTests.oneCardPerRotation(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void playersSwapCardsInTheReader(GameTestHelper helper) {
		LoomTests.playersSwapCardsInTheReader(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 400)
	public void hoppersBringOneChainAfterAnother(GameTestHelper helper) {
		LoomTests.hoppersBringOneChainAfterAnother(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 300)
	public void funnelsAndBeltsBringCards(GameTestHelper helper) {
		LoomTests.funnelsAndBeltsBringCards(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 200)
	public void remembersWhichCardItIsAt(GameTestHelper helper) {
		LoomTests.remembersWhichCardItIsAt(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 200)
	public void gogglesShowTheSignal(GameTestHelper helper) {
		LoomTests.gogglesShowTheSignal(new TestRoom(helper));
	}

	@GameTest(structure = ROOM, maxTicks = 100)
	public void readersFromSchematicsAreEmpty(GameTestHelper helper) {
		LoomTests.readersFromSchematicsAreEmpty(new TestRoom(helper));
	}
}
