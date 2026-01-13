import { Sun, CloudSun, Moon } from "lucide-react";

type GreetingWithNameProps = {
    name?: string;
};

export const GreetingWithName: React.FC<GreetingWithNameProps> = ({ name }) => {
    const hour = new Date().getHours();

    let icon: React.ReactNode;
    let greetingText: string;

    if (hour < 12) {
        icon = <Sun className="text-yellow-400" size={24} />;
        greetingText = "Good Morning";
    } else if (hour < 18) {
        icon = <CloudSun className="text-blue-400" size={24} />;
        greetingText = "Good Afternoon";
    } else {
        icon = <Moon className="text-indigo-500" size={24} />;
        greetingText = "Good Evening";
    }

    return (
        <span className="flex items-center space-x-2">
            {icon}
            <span>
                {greetingText}
                {name ? `, ${name}` : ""}
            </span>
        </span>
    );
};
