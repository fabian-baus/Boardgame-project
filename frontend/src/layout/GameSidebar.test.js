import GameSidebar from "./GameSidebar";
import { render, screen } from "../test-utils";

describe('GameSidebar', () => {

    test('renders public links correctly when not logged in', () => {
        render(<GameSidebar roles={[]} />);
        
        const linkHomeElement = screen.getByRole('link', { name: /Home/i });
        expect(linkHomeElement).toBeInTheDocument();

        const linkLoginElement = screen.getByRole('link', { name: /Login/i });
        expect(linkLoginElement).toBeInTheDocument();

        const linkRegisterElement = screen.getByRole('link', { name: /Register/i });
        expect(linkRegisterElement).toBeInTheDocument();
    });

    test('renders more section toggle', () => {
        render(<GameSidebar roles={[]} />);
        
        const moreButton = screen.getByRole('button', { name: /More/i });
        expect(moreButton).toBeInTheDocument();
    });

    test('logo links to home', () => {
        render(<GameSidebar roles={[]} />);
        
        const logoLink = screen.getByRole('link', { name: /Pocket Imperium/i });
        expect(logoLink).toHaveAttribute('href', '/');
    });

});
