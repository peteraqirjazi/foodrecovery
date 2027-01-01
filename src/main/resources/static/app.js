const API_URL = "/api/listings";

async function loadListings() {
    const container = document.getElementById("listings");

    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Could not load listings");
        }

        const listings = await response.json();

        container.replaceChildren();

        if (listings.length === 0) {
            container.textContent = "No food listings yet.";
            return;
        }

        for (const listing of listings) {
            const card = document.createElement("article");
            card.className = "listing";

            const title = document.createElement("h3");
            title.textContent = listing.foodName;
            card.appendChild(title);

            const details = [
                `Business: ${listing.businessName}`,
                `Servings: ${listing.servings}`,
                `Allergens: ${listing.allergens || "Unknown"}`,
                `Pickup: ${new Date(
                    listing.pickupDeadline
                ).toLocaleString()}`,
                `Status: ${listing.status}`,
                listing.description || ""
            ];

            for (const detail of details) {
                const paragraph = document.createElement("p");
                paragraph.textContent = detail;
                card.appendChild(paragraph);
            }

            container.appendChild(card);
        }
    } catch (error) {
        container.textContent = error.message;
    }
}

document.getElementById("listingForm")
    .addEventListener("submit", async function(event) {
        event.preventDefault();

        const message = document.getElementById("message");

        const listing = {
            foodName: document.getElementById("foodName").value,
            businessName: document.getElementById("businessName").value,
            servings: Number(document.getElementById("servings").value),
            allergens: document.getElementById("allergens").value,
            description: document.getElementById("description").value,
            pickupDeadline: new Date(
                document.getElementById("pickupDeadline").value
            ).toISOString()
        };

        try {
            const response = await fetch(API_URL, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(listing)
            });

            if (!response.ok) {
                throw new Error("Failed to create listing.");
            }

            message.textContent = "Listing created successfully!";
            this.reset();

            await loadListings();

        } catch (error) {
            message.textContent = error.message;
        }
    });

loadListings();